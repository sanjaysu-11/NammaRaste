package com.nammaraste.reporter.ui.history

import android.app.Application
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.AndroidViewModel
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammaraste.reporter.R
import com.nammaraste.reporter.data.local.ReportDatabase
import com.nammaraste.reporter.data.model.Report
import com.nammaraste.reporter.data.repository.ReportRepository
import com.nammaraste.reporter.databinding.FragmentHistoryBinding
import com.nammaraste.reporter.databinding.ItemReportBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ─────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ReportRepository

    init {
        val dao = ReportDatabase.getDatabase(application).reportDao()
        repository = ReportRepository(dao)
    }

    val allReports = repository.allReports
}

// ─────────────────────────────────────────────
// RecyclerView Adapter
// ─────────────────────────────────────────────

class ReportAdapter(
    private val onItemClick: (Report) -> Unit
) : ListAdapter<Report, ReportAdapter.ReportViewHolder>(ReportDiffCallback()) {

    inner class ReportViewHolder(
        private val binding: ItemReportBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(report: Report) {
            binding.tvTicketId.text = report.ticketId
            binding.tvIssueType.text = "${report.issueType.emoji} ${report.issueType.displayName}"
            binding.tvLocation.text = report.locationName
            binding.tvStatus.text = report.status.displayName

            when (report.status.name) {
                "RESOLVED" -> {
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_green)
                }
                "IN_PROGRESS" -> {
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_orange)
                }
                else -> {
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_gray)
                }
            }

            when (report.severity.name) {
                "HIGH" -> binding.tvSeverity.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.red_high)
                )
                "MEDIUM" -> binding.tvSeverity.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.amber_medium)
                )
                else -> binding.tvSeverity.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.green_success)
                )
            }
            binding.tvDate.text = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                .format(Date(report.timestamp))
            binding.tvSeverity.text = report.severity?.displayName ?: "Unknown"

            binding.root.setOnClickListener { onItemClick(report) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val binding = ItemReportBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ReportViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class ReportDiffCallback : DiffUtil.ItemCallback<Report>() {
    override fun areItemsTheSame(oldItem: Report, newItem: Report) =
        oldItem.ticketId == newItem.ticketId

    override fun areContentsTheSame(oldItem: Report, newItem: Report) =
        oldItem == newItem
}

// ─────────────────────────────────────────────
// Fragment
// ─────────────────────────────────────────────

/**
 * HistoryFragment shows all reports submitted by the user, stored locally in Room.
 * Uses LiveData so the list updates automatically when a new report is added.
 */
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HistoryViewModel by viewModels()
    private lateinit var adapter: ReportAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeReports()
    }

    private fun setupRecyclerView() {
        adapter = ReportAdapter { report ->
            // Navigate to tracker with this ticket ID
            // In a real app: navController.navigate(...)
            //Toast.makeText(context, "Opening ${report.ticketId}", Toast.LENGTH_SHORT).show()

        }
        binding.recyclerReports.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@HistoryFragment.adapter
        }
//        binding.recyclerReports.layoutAnimation =
//            android.view.animation.AnimationUtils.loadLayoutAnimation(
//                context,
//                android.R.anim.slide_in_left
//            )
    }

    private fun observeReports() {
        viewModel.allReports.observe(viewLifecycleOwner) { reports ->
            adapter.submitList(reports)

            if (reports.isEmpty()) {
                binding.layoutEmpty.visibility = View.VISIBLE
                binding.recyclerReports.visibility = View.GONE
            } else {
                binding.layoutEmpty.visibility = View.GONE
                binding.recyclerReports.visibility = View.VISIBLE
                binding.tvReportCount.text = "${reports.size} report${if (reports.size != 1) "s" else ""}"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
