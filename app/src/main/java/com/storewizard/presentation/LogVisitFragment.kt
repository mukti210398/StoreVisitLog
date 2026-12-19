package com.storewizard.presentation

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.storewizard.MainActivity
import com.storewizard.R
import com.storewizard.databinding.FragmentLogVisitBinding
import com.storewizard.domain.VisitOutcome
import kotlinx.coroutines.launch

class LogVisitFragment : Fragment(R.layout.fragment_log_visit) {
    private val model: LogVisitViewModel by viewModels()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentLogVisitBinding.bind(view)
        val outcomes = VisitOutcome.values()
        binding.outcome.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item,
            outcomes.map { it.name.lowercase().replace('_', ' ').replaceFirstChar { c -> c.uppercase() } })
        binding.save.setOnClickListener {
            val name = binding.shopName.text.toString().trim()
            if (name.isEmpty()) {
                binding.shopName.error = "Enter a shop name"
                return@setOnClickListener
            }
            val outcome = outcomes[binding.outcome.selectedItemPosition]
            val note = binding.note.text.toString()
            binding.save.isEnabled = false
            binding.error.text = ""
            viewLifecycleOwner.lifecycleScope.launch {
                val saved = model.save(name, outcome, note)
                binding.save.isEnabled = true
                if (saved) {
                    binding.shopName.text.clear()
                    binding.note.text.clear()
                    binding.outcome.setSelection(0)
                    (activity as? MainActivity)?.showVisits()
                } else {
                    binding.error.text = "Couldn’t save the visit. Please try again."
                }
            }
        }
    }
}
