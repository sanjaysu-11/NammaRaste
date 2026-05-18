package com.nammaraste.reporter.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data class representing an infrastructure report.
 * Stored locally in Room database on the device — no internet needed.
 */
@Entity(tableName = "reports")
data class Report(
    @PrimaryKey
    val ticketId: String,          // e.g. "NR-482710"
    val issueType: IssueType,
    val severity: Severity,
    val photoPath: String,         // Local file path of captured image
    val latitude: Double,
    val longitude: Double,
    val locationName: String,      // Human-readable address
    val timestamp: Long = System.currentTimeMillis(),
    val status: ReportStatus = ReportStatus.PENDING,
    val userId: String = "local_user"
)

enum class IssueType(val displayName: String, val emoji: String) {
    POTHOLE("Pothole", "🕳️"),
    BROKEN_LIGHT("Broken Streetlight", "💡"),
    BLOCKED_DRAIN("Blocked Drain", "🌊"),
    DAMAGED_SIGN("Damaged Sign", "⚠️")
}

enum class Severity(val displayName: String, val level: Int) {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3)
}

enum class ReportStatus(val displayName: String) {
    PENDING("Pending"),
    UNDER_REVIEW("Under Review"),
    ASSIGNED("Assigned to Team"),
    IN_PROGRESS("Work in Progress"),
    RESOLVED("Resolved")
}
