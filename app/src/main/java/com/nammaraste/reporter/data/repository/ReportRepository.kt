package com.nammaraste.reporter.data.repository

import androidx.lifecycle.LiveData
import com.nammaraste.reporter.data.local.ReportDao
import com.nammaraste.reporter.data.model.Report
import com.nammaraste.reporter.data.model.ReportStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository using only local Room database.
 * No Firebase or internet connection required.
 * All data is stored permanently on the device.
 */
class ReportRepository(private val reportDao: ReportDao) {

    // Observe all reports as LiveData — UI updates automatically
    val allReports: LiveData<List<Report>> = reportDao.getAllReports()

    /**
     * Save a new report to the local Room database.
     * Returns the ticket ID on success.
     */
    suspend fun submitReport(report: Report): Result<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            reportDao.insertReport(report)
            Result.success(report.ticketId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Find a report by its Ticket ID from local Room DB only.
     */
    suspend fun getReportByTicketId(ticketId: String): Report? = withContext(Dispatchers.IO) {
        reportDao.getReportByTicketId(ticketId)
    }

    /**
     * Update the status of a report locally.
     */
    suspend fun updateReportStatus(ticketId: String, status: ReportStatus) =
        withContext(Dispatchers.IO) {
            reportDao.updateStatus(ticketId, status.name)
        }

    /**
     * Delete a report from local DB.
     */
    suspend fun deleteReport(report: Report) = withContext(Dispatchers.IO) {
        reportDao.deleteReport(report)
    }

    /**
     * Get total number of reports submitted.
     */
    suspend fun getTotalReportCount(): Int = withContext(Dispatchers.IO) {
        reportDao.getTotalCount()
    }
}
