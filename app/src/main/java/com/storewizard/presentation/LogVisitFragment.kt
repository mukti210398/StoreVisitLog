package com.storewizard.presentation

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.storewizard.MainActivity
import com.storewizard.R
import com.storewizard.StoreWizardApp
import com.storewizard.databinding.FragmentLogVisitBinding
import com.storewizard.domain.VisitOutcome
import kotlinx.coroutines.launch

class LogVisitFragment : Fragment(R.layout.fragment_log_visit) {
    private val model: LogVisitViewModel by viewModels {
        (requireActivity().application as StoreWizardApp).component.viewModelFactory()
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentLogVisitBinding.bind(view)
        val outcomes = VisitOutcome.values()
        binding.outcome.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item,
            outcomes.map { it.name.lowercase().replace('_', ' ').replaceFirstChar { c -> c.uppercase() } })
        binding.save.setOnClickListener {
            val name = binding.shopName.text.toString().trim()
            if (name.isEmpty()) {
                binding.shopName.error = getString(R.string.name_required)
                return@setOnClickListener
            }
            val outcome = outcomes[binding.outcome.selectedItemPosition]
            val note = binding.note.text.toString()
            model.save(name, outcome, note)
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.state.collect { state ->
                    binding.save.isEnabled = state != SaveState.SAVING
                    binding.error.text = if (state == SaveState.ERROR) getString(R.string.save_error) else ""
                    if (state == SaveState.SAVED) {
                        binding.shopName.text.clear()
                        binding.note.text.clear()
                        binding.outcome.setSelection(0)
                        (activity as? MainActivity)?.showVisits()
                        model.acknowledgeSave()
                    }
                }
            }
        }
    }
}
