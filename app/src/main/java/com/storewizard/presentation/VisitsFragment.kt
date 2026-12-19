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
import com.storewizard.R
import com.storewizard.StoreWizardApp
import com.storewizard.databinding.FragmentVisitsBinding
import kotlinx.coroutines.launch

class VisitsFragment : Fragment(R.layout.fragment_visits) {
    private val model: VisitsViewModel by viewModels {
        (requireActivity().application as StoreWizardApp).component.viewModelFactory()
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentVisitsBinding.bind(view)
        val adapter = VisitAdapter { model.retry(it) }
        binding.visits.layoutManager = LinearLayoutManager(requireContext())
        binding.visits.adapter = adapter
        binding.visits.addItemDecoration(VisitDivider(resources))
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
