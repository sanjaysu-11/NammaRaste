package com.nammaraste.reporter.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.nammaraste.reporter.data.model.IssueType
import com.nammaraste.reporter.data.model.Report
import com.nammaraste.reporter.data.model.ReportStatus
import com.nammaraste.reporter.data.model.Severity

/**
 * Room database — stores all reports locally on the device permanently.
 * No internet connection required at any point.
 */
@Database(entities = [Report::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class ReportDatabase : RoomDatabase() {

    abstract fun reportDao(): ReportDao

    companion object {
        @Volatile
        private var INSTANCE: ReportDatabase? = null

        fun getDatabase(context: Context): ReportDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ReportDatabase::class.java,
                    "namma_raste_local_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

/**
 * Type converters so Room can store custom enums as Strings.
 */
class Converters {

    @TypeConverter
    fun fromIssueType(value: IssueType): String = value.name

    @TypeConverter
    fun toIssueType(value: String): IssueType = IssueType.valueOf(value)

    @TypeConverter
    fun fromSeverity(value: Severity): String = value.name

    @TypeConverter
    fun toSeverity(value: String): Severity = Severity.valueOf(value)

    @TypeConverter
    fun fromReportStatus(value: ReportStatus): String = value.name

    @TypeConverter
    fun toReportStatus(value: String): ReportStatus = ReportStatus.valueOf(value)
}
