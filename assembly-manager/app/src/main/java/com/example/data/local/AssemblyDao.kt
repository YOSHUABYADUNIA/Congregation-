package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AssemblyDao {
    // Congregations
    @Query("SELECT * FROM congregations ORDER BY name ASC")
    fun observeCongregations(): Flow<List<CongregationEntity>>

    @Query("SELECT COUNT(*) FROM congregations")
    suspend fun countCongregations(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCongregation(item: CongregationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCongregations(items: List<CongregationEntity>)

    // Memberships
    @Query("SELECT * FROM memberships WHERE congregationId = :congregationId ORDER BY fullName ASC")
    fun observeMemberships(congregationId: String): Flow<List<MembershipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMembership(item: MembershipEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemberships(items: List<MembershipEntity>)

    // COBE (Confidential)
    @Query("SELECT * FROM cobe_agendas WHERE congregationId = :congregationId ORDER BY meetingDate DESC")
    fun observeCobeAgendas(congregationId: String): Flow<List<CobeAgendaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCobeAgenda(item: CobeAgendaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCobeAgendas(items: List<CobeAgendaEntity>)

    @Query("SELECT * FROM cobe_decisions WHERE congregationId = :congregationId ORDER BY updatedAt DESC")
    fun observeCobeDecisions(congregationId: String): Flow<List<CobeDecisionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCobeDecision(item: CobeDecisionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCobeDecisions(items: List<CobeDecisionEntity>)

    // VCM
    @Query("SELECT * FROM weekly_programs WHERE congregationId = :congregationId ORDER BY updatedAt DESC")
    fun observeWeeklyPrograms(congregationId: String): Flow<List<WeeklyProgramEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyProgram(item: WeeklyProgramEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyPrograms(items: List<WeeklyProgramEntity>)

    @Query("SELECT * FROM vcm_assignments WHERE congregationId = :congregationId ORDER BY updatedAt ASC")
    fun observeVcmAssignments(congregationId: String): Flow<List<VcmAssignmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVcmAssignment(item: VcmAssignmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVcmAssignments(items: List<VcmAssignmentEntity>)

    // Publishers & Secretariat
    @Query("SELECT * FROM publishers WHERE congregationId = :congregationId ORDER BY fullName ASC")
    fun observePublishers(congregationId: String): Flow<List<PublisherEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPublisher(item: PublisherEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPublishers(items: List<PublisherEntity>)

    @Query("SELECT * FROM service_reports WHERE congregationId = :congregationId ORDER BY reportMonth DESC, publisherName ASC")
    fun observeServiceReports(congregationId: String): Flow<List<ServiceReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertServiceReport(item: ServiceReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertServiceReports(items: List<ServiceReportEntity>)

    @Query("UPDATE service_reports SET isLocked = 1, updatedAt = :now WHERE congregationId = :congregationId AND reportMonth = :month")
    suspend fun lockMonthReports(congregationId: String, month: String, now: Long)

    @Query("UPDATE service_reports SET isLocked = 0, reopenJustification = :justification, updatedAt = :now WHERE congregationId = :congregationId AND reportMonth = :month")
    suspend fun reopenMonthReports(congregationId: String, month: String, justification: String, now: Long)

    // Service Groups & Territories
    @Query("SELECT * FROM service_groups WHERE congregationId = :congregationId ORDER BY name ASC")
    fun observeServiceGroups(congregationId: String): Flow<List<ServiceGroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertServiceGroup(item: ServiceGroupEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertServiceGroups(items: List<ServiceGroupEntity>)

    @Query("SELECT * FROM territories WHERE congregationId = :congregationId ORDER BY territoryCode ASC")
    fun observeTerritories(congregationId: String): Flow<List<TerritoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTerritory(item: TerritoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTerritories(items: List<TerritoryEntity>)

    // Calendar & Tasks
    @Query("SELECT * FROM calendar_events WHERE congregationId = :congregationId ORDER BY dateIso ASC, timeLabel ASC")
    fun observeCalendarEvents(congregationId: String): Flow<List<CalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCalendarEvent(item: CalendarEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCalendarEvents(items: List<CalendarEventEntity>)

    @Query("SELECT * FROM tasks WHERE congregationId = :congregationId ORDER BY dueDate ASC")
    fun observeTasks(congregationId: String): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(item: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasks(items: List<TaskEntity>)

    // Notifications & Documents
    @Query("SELECT * FROM notifications WHERE congregationId = :congregationId ORDER BY createdAt DESC")
    fun observeNotifications(congregationId: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotification(item: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotifications(items: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun markNotificationRead(notificationId: String)

    @Query("SELECT * FROM documents WHERE congregationId = :congregationId ORDER BY createdAt DESC")
    fun observeDocuments(congregationId: String): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDocument(item: DocumentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDocuments(items: List<DocumentEntity>)

    // Audit & Sync Queue
    @Query("SELECT * FROM audit_logs WHERE (:congregationId IS NULL OR congregationId = :congregationId OR congregationId IS NULL) ORDER BY createdAt DESC LIMIT 100")
    fun observeAuditLogs(congregationId: String?): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(item: AuditLogEntity)

    @Query("SELECT * FROM sync_operations ORDER BY createdAt DESC LIMIT 100")
    fun observeSyncOperations(): Flow<List<SyncOperationEntity>>

    @Query("SELECT * FROM sync_operations WHERE status IN ('PENDING_SYNC', 'FAILED')")
    suspend fun getPendingSyncOperations(): List<SyncOperationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyncOperation(item: SyncOperationEntity)

    // Support Requests (Central Admin)
    @Query("SELECT * FROM support_requests ORDER BY createdAt DESC")
    fun observeSupportRequests(): Flow<List<SupportRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupportRequest(item: SupportRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupportRequests(items: List<SupportRequestEntity>)
}
