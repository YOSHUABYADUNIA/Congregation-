package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CongregationEntity::class,
        MembershipEntity::class,
        CobeAgendaEntity::class,
        CobeDecisionEntity::class,
        WeeklyProgramEntity::class,
        VcmAssignmentEntity::class,
        PublisherEntity::class,
        ServiceReportEntity::class,
        ServiceGroupEntity::class,
        TerritoryEntity::class,
        CalendarEventEntity::class,
        TaskEntity::class,
        NotificationEntity::class,
        DocumentEntity::class,
        AuditLogEntity::class,
        SyncOperationEntity::class,
        SupportRequestEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AssemblyDatabase : RoomDatabase() {
    abstract fun assemblyDao(): AssemblyDao

    companion object {
        @Volatile
        private var instance: AssemblyDatabase? = null

        fun getInstance(context: Context): AssemblyDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AssemblyDatabase::class.java,
                    "assembly_manager_offline.db",
                ).build().also { instance = it }
            }
    }
}
