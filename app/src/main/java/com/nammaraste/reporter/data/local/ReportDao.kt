package com.nammaraste.reporter.data.local

import androidx.lifecycle.LiveData
import androidx.room.*
import com.nammaraste.reporter.data.model.Report

/**
 * Data Access Object for all local Room database operations on Reports.
 */
@Dao
interface ReportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: Report)

    @Query("SELECT * FROM reports ORDER BY timestamp DESC")
    fun getAllReports(): LiveData<List<Report>>

    @Query("SELECT * FROM reports WHERE ticketId = :ticketId")
    suspend fun getReportByTicketId(ticketId: String): Report?

    @Query("UPDATE reports SET status = :status WHERE ticketId = :ticketId")
    suspend fun updateStatus(ticketId: String, status: String)

    @Delete
    suspend fun deleteReport(report: Report)

    @Query("SELECT COUNT(*) FROM reports")
    suspend fun getTotalCount(): Int

    @Query("SELECT * FROM reports WHERE issueType = :type ORDER BY timestamp DESC")
    fun getReportsByType(type: String): LiveData<List<Report>>

    @Query("SELECT * FROM reports WHERE status = :status ORDER BY timestamp DESC")
    fun getReportsByStatus(status: String): LiveData<List<Report>>
}
