package com.nammaraste.reporter.ui.tracker

import android.app.Application
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.nammaraste.reporter.data.local.ReportDatabase
import com.nammaraste.reporter.data.model.Report
import com.nammaraste.reporter.data.model.ReportStatus
import com.nammaraste.reporter.data.repository.ReportRepository
import com.nammaraste.reporter.databinding.FragmentTrackerBinding
import com.nammaraste.reporter.utils.TicketIdGenerator
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────
// ViewModel — queries local Room DB only
// ─────────────────────────────────────────────

class TrackerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ReportRepository

    val trackedReport = MutableLiveData<Report?>()
    val isLoading = MutableLiveData(false)
    val errorMessage = MutableLiveData<String?>()

    init {
        val dao = ReportDatabase.getDatabase(application).reportDao()
        repository = ReportRepository(dao)
    }

    fun trackTicket(ticketId: String) {
        if (!TicketIdGenerator.isValid(ticketId)) {
            errorMessage.value = "Invalid format. Use NR-XXXXXX"
            return
        }
        isLoading.value = true
        errorMessage.value = null

        viewModelScope.launch {
            // Searches only local Room DB
            val report = repository.getReportByTicketId(ticketId)
            trackedReport.postValue(report)
            isLoading.postValue(false)
            if (report == null) {
                errorMessage.postValue("Ticket not found. Please enter valid ID")
            }
        }
    }
}

// ─────────────────────────────────────────────
// Fragment
// ─────────────────────────────────────────────

class TrackerFragment : Fragment() {

    private var _binding: FragmentTrackerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TrackerViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTrackerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModel()

        binding.btnTrack.setOnClickListener {
            val ticketId = binding.etTicketId.text.toString().trim().uppercase()
            if (ticketId.isEmpty()) {
                binding.etTicketId.error = "Enter a Ticket ID"
                return@setOnClickListener
            }
            viewModel.trackTicket(ticketId)
        }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnTrack.isEnabled = !loading
        }

        viewModel.trackedReport.observe(viewLifecycleOwner) { report ->
            report?.let { displayReport(it) }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                binding.cardTrackResult.visibility = View.GONE
            }
        }
    }

    private fun displayReport(report: Report) {
        binding.cardTrackResult.visibility = View.VISIBLE
        binding.tvTrackedTicketId.text = report.ticketId
        binding.tvTrackedType.text = "${report.issueType.emoji} ${report.issueType.displayName}"
        binding.tvTrackedLocation.text = report.locationName
        binding.tvTrackedStatus.text = report.status.displayName
        updateProgressSteps(report.status)
    }

    private fun updateProgressSteps(status: ReportStatus) {
        val steps: List<View> = listOf(
            binding.stepReceived.root,
            binding.stepUnderReview.root,
            binding.stepAssigned.root,
            binding.stepInProgress.root,
            binding.stepResolved.root
        )

        val activeIndex = status.ordinal

        steps.forEachIndexed { index, stepView ->
            when {
                index < activeIndex -> stepView.setState(StepState.COMPLETED)
                index == activeIndex -> stepView.setState(StepState.ACTIVE)
                else -> stepView.setState(StepState.PENDING)
            }
        }
    }
    private fun View.setState(state: StepState) {
        when (state) {
            StepState.COMPLETED -> {
                this.alpha = 1f
            }
            StepState.ACTIVE -> {
                this.alpha = 1f
            }
            StepState.PENDING -> {
                this.alpha = 0.3f
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

enum class StepState { COMPLETED, ACTIVE, PENDING }
