package com.nammaraste.reporter.ui.report

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.nammaraste.reporter.data.local.ReportDatabase
import com.nammaraste.reporter.data.model.IssueType
import com.nammaraste.reporter.data.model.Report
import com.nammaraste.reporter.data.model.Severity
import com.nammaraste.reporter.data.repository.ReportRepository
import com.nammaraste.reporter.utils.LocationHelper
import com.nammaraste.reporter.utils.TicketIdGenerator
import kotlinx.coroutines.launch

/**
 * ViewModel for the Report submission screen.
 * Uses only local Room DB — no Firebase, no internet needed.
 */
class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ReportRepository
    private val locationHelper = LocationHelper(application)

    private val _uiState = MutableLiveData<ReportUiState>(ReportUiState.Idle)
    val uiState: LiveData<ReportUiState> = _uiState

    private val _locationResult = MutableLiveData<LocationHelper.LocationResult?>()
    val locationResult: LiveData<LocationHelper.LocationResult?> = _locationResult

    var selectedIssueType: IssueType = IssueType.POTHOLE
    var selectedSeverity: Severity = Severity.MEDIUM
    var capturedPhotoPath: String = ""

    init {
        val dao = ReportDatabase.getDatabase(application).reportDao()
        repository = ReportRepository(dao)
    }

    fun fetchLocation() {
        _uiState.value = ReportUiState.FetchingLocation
        viewModelScope.launch {
            val location = locationHelper.getCurrentLocation()
            _locationResult.postValue(location)
            if (location != null) {
                _uiState.postValue(ReportUiState.LocationReady(location.address))
            } else {
                _uiState.postValue(ReportUiState.LocationError)
            }
        }
    }

    /**
     * Submit report — saves ONLY to local Room DB.
     * Works fully offline. Completes in under 3 clicks.
     */
    fun submitReport() {
        val location = _locationResult.value
        if (capturedPhotoPath.isEmpty()) {
            _uiState.value = ReportUiState.Error("Please capture a photo first")
            return
        }
        if (location == null) {
            _uiState.value = ReportUiState.Error("Location not available yet")
            return
        }

        _uiState.value = ReportUiState.Submitting

        val ticketId = TicketIdGenerator.generate()

        val report = Report(
            ticketId = ticketId,
            issueType = selectedIssueType,
            severity = selectedSeverity,
            photoPath = capturedPhotoPath,
            latitude = location.latitude,
            longitude = location.longitude,
            locationName = location.address
        )

        viewModelScope.launch {
            val result = repository.submitReport(report)
            result.onSuccess {
                _uiState.postValue(ReportUiState.Success(ticketId))
            }.onFailure { error ->
                _uiState.postValue(ReportUiState.Error(error.message ?: "Submission failed"))
            }
        }
    }

    fun resetState() {
        _uiState.value = ReportUiState.Idle
        capturedPhotoPath = ""
        selectedIssueType = IssueType.POTHOLE
        selectedSeverity = Severity.MEDIUM
    }
}

sealed class ReportUiState {
    object Idle : ReportUiState()
    object FetchingLocation : ReportUiState()
    data class LocationReady(val address: String) : ReportUiState()
    object LocationError : ReportUiState()
    object Submitting : ReportUiState()
    data class Success(val ticketId: String) : ReportUiState()
    data class Error(val message: String) : ReportUiState()
}
