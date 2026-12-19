package com.storewizard.presentation

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import android.view.LayoutInflater
import android.view.ViewGroup
import com.storewizard.R
import com.storewizard.databinding.FragmentVisitsBinding
import com.storewizard.databinding.ItemVisitBinding
import com.storewizard.domain.*
import kotlinx.coroutines.launch

class VisitsFragment : Fragment(R.layout.fragment_visits) {
    private val model: VisitsViewModel by viewModels()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentVisitsBinding.bind(view)
        val adapter = VisitAdapter { model.retry(it) }
        binding.visits.layoutManager = LinearLayoutManager(requireContext())
        binding.visits.adapter = adapter
        binding.retryLoad.setOnClickListener { model.reload() }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.state.collect { state ->
                    binding.retryLoad.isVisible = state is VisitsState.Error
                    binding.visits.isVisible = state is VisitsState.Ready && state.visits.isNotEmpty()
                    binding.message.isVisible = state !is VisitsState.Ready || state.visits.isEmpty()
                    binding.message.text = when (state) {
                        VisitsState.Loading -> getString(R.string.loading)
                        VisitsState.Error -> getString(R.string.load_error)
                        is VisitsState.Ready -> getString(R.string.empty)
                    }
                    if (state is VisitsState.Ready) adapter.submitList(state.visits)
                }
            }
        }
    }
}

private class VisitAdapter(private val retry: (String) -> Unit) :
    ListAdapter<Visit, VisitAdapter.Holder>(object : DiffUtil.ItemCallback<Visit>() {
        override fun areItemsTheSame(oldItem: Visit, newItem: Visit) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Visit, newItem: Visit) = oldItem == newItem
    }) {
    class Holder(val binding: ItemVisitBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        ItemVisitBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val visit = getItem(position)
        with(holder.binding) {
            shop.text = visit.shopName
            details.text = "${visit.outcome.name.replace('_', ' ')} · ${visit.syncStatus}\n${visit.note}"
            this.retry.isVisible = visit.syncStatus == SyncStatus.FAILED
            this.retry.setOnClickListener { retry(visit.id) }
        }
    }
}
