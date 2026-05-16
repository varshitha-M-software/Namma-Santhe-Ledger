package com.nammasanthe.ledger.ui.todaysummary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.nammasanthe.ledger.databinding.FragmentTodaySummaryBinding
import com.nammasanthe.ledger.viewmodel.HomeViewModel

class TodaySummaryFragment : Fragment() {

    private var _binding: FragmentTodaySummaryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTodaySummaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.todaySales.observe(viewLifecycleOwner) { sales ->
            binding.tvTodaySales.text = String.format("₹%.0f", sales ?: 0.0)
        }

        viewModel.todayPayments.observe(viewLifecycleOwner) { payments ->
            binding.tvTodayPayments.text = String.format("₹%.0f", payments ?: 0.0)
        }

        viewModel.totalOutstanding.observe(viewLifecycleOwner) { total ->
            binding.tvTotalOutstanding.text = String.format("₹%.0f", total ?: 0.0)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
