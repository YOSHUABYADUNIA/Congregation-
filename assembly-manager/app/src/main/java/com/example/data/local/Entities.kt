package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "congregations")
data class CongregationEntity(
    @PrimaryKey val id: String,
    val code: String,
    val name: String,
    val city: String,
    val country: String,
    val address: String,
    val status: String, // active, suspended, disabled
    val enabledModulesCsv: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "memberships",
    indices = [Index("congregationId"), Index("userId")],
)
data class MembershipEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val userId: String,
    val userEmail: String,
    val fullName: String,
    val roleId: String,
    val status: String, // active, invited, suspended
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "cobe_agendas",
    indices = [Index("congregationId")],
)
data class CobeAgendaEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val title: String,
    val meetingDate: String,
    val topics: String,
    val chairPerson: String,
    val openingPrayer: String,
    val closingPrayer: String,
    val visitingSpeaker: String,
    val publicTalkTitle: String,
    val isConfidential: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "cobe_decisions",
    indices = [Index("congregationId")],
)
data class CobeDecisionEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val summary: String,
    val responsibleName: String,
    val dueDate: String,
    val status: String, // todo, in_progress, done
    val isConfidential: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "weekly_programs",
    indices = [Index("congregationId")],
)
data class WeeklyProgramEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val weekLabel: String,
    val bibleReading: String,
    val chairmanName: String,
    val openingPrayer: String,
    val closingPrayer: String,
    val isPublished: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "vcm_assignments",
    indices = [Index("congregationId"), Index("programId")],
)
data class VcmAssignmentEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val programId: String,
    val section: String,
    val partTitle: String,
    val durationMinutes: Int,
    val assigneeName: String,
    val assistantName: String,
    val substituteName: String,
    val humanValidated: Boolean,
    val status: String, // pending, confirmed, substituted
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "publishers",
    indices = [Index("congregationId")],
)
data class PublisherEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val fullName: String,
    val gender: String, // M or F
    val serviceStatus: String, // publisher, auxiliary_pioneer, regular_pioneer
    val privilege: String, // none, elder, ministerial_servant
    val groupId: String?,
    val phone: String,
    val email: String,
    val isActive: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "service_reports",
    indices = [Index("congregationId"), Index("publisherId")],
)
data class ServiceReportEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val publisherId: String,
    val publisherName: String,
    val reportMonth: String, // YYYY-MM
    val participated: Boolean,
    val hours: Double?,
    val bibleStudies: Int,
    val remarks: String,
    val isLocked: Boolean = false,
    val reopenJustification: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "service_groups",
    indices = [Index("congregationId")],
)
data class ServiceGroupEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val name: String,
    val overseerName: String,
    val assistantName: String,
    val meetingLocation: String,
    val nextVisitDate: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "territories",
    indices = [Index("congregationId")],
)
data class TerritoryEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val territoryCode: String,
    val description: String,
    val status: String, // available, assigned, completed
    val assignedToName: String?,
    val assignedDate: String?,
    val lastCompletedDate: String?,
    val centerLat: Double,
    val centerLng: Double,
    val coveragePercent: Int,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "calendar_events",
    indices = [Index("congregationId")],
)
data class CalendarEventEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val title: String,
    val category: String, // meeting, vcm, public_talk, group_visit, task_deadline
    val dateIso: String, // YYYY-MM-DD
    val timeLabel: String, // HH:mm
    val location: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "tasks",
    indices = [Index("congregationId")],
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val title: String,
    val description: String,
    val assigneeName: String,
    val startDate: String,
    val dueDate: String,
    val priority: String, // high, medium, low
    val status: String, // todo, in_progress, done, suspended
    val comments: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "notifications",
    indices = [Index("congregationId")],
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val category: String,
    val title: String,
    val body: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "documents",
    indices = [Index("congregationId")],
)
data class DocumentEntity(
    @PrimaryKey val id: String,
    val congregationId: String,
    val title: String,
    val category: String,
    val format: String, // PDF, CSV, NOTE
    val isConfidential: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "audit_logs",
    indices = [Index("congregationId")],
)
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val congregationId: String?,
    val actorName: String,
    val actorRole: String,
    val action: String,
    val entityType: String,
    val justification: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "sync_operations",
    indices = [Index("congregationId"), Index("status")],
)
data class SyncOperationEntity(
    @PrimaryKey val id: String,
    val congregationId: String?,
    val entityType: String,
    val entityId: String,
    val operation: String, // INSERT, UPDATE, DELETE
    val payloadJson: String,
    val status: String, // LOCAL_DEMO, PENDING_SYNC, SYNCED, CONFLICT, FAILED
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val syncedAt: Long? = null,
)

@Entity(tableName = "support_requests")
data class SupportRequestEntity(
    @PrimaryKey val id: String,
    val congregationCode: String,
    val subject: String,
    val status: String, // open, resolved
    val createdAt: Long = System.currentTimeMillis(),
)
