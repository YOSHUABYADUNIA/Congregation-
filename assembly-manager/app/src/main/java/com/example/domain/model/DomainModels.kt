package com.example.domain.model

enum class SyncStatus {
    LOCAL_DEMO,
    PENDING_SYNC,
    SYNCED,
    CONFLICT,
    FAILED,
}

enum class CongregationStatus(val key: String) {
    ACTIVE("active"),
    SUSPENDED("suspended"),
    DISABLED("disabled");

    companion object {
        fun fromKey(key: String): CongregationStatus =
            entries.firstOrNull { it.key == key } ?: ACTIVE
    }
}

enum class AuthMode {
    LOGGED_OUT,
    DEMO,
    SUPABASE,
}

data class UserSession(
    val userId: String,
    val email: String,
    val fullName: String,
    val authMode: AuthMode,
    val activeCongregationId: String,
    val activeRole: AppRole,
    val accessToken: String? = null,
)

data class SyncSummary(
    val isOnline: Boolean = false,
    val isSupabaseConfigured: Boolean = false,
    val isDemoMode: Boolean = true,
    val pendingCount: Int = 0,
    val failedCount: Int = 0,
    val syncedCount: Int = 0,
    val lastMessage: String? = null,
)

data class ParticipantSuggestion(
    val publisherId: String,
    val fullName: String,
    val recentAssignmentCount: Int,
    val reason: String,
)
