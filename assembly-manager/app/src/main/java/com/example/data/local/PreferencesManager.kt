package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "assembly_manager_prefs")

data class NotificationPreferences(
    val assignments: Boolean = true,
    val deadlines: Boolean = true,
    val reports: Boolean = true,
    val meetings: Boolean = true,
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val ACTIVE_CONGREGATION_ID = stringPreferencesKey("active_congregation_id")
        val NOTIF_ASSIGNMENTS = booleanPreferencesKey("notif_assignments")
        val NOTIF_DEADLINES = booleanPreferencesKey("notif_deadlines")
        val NOTIF_REPORTS = booleanPreferencesKey("notif_reports")
        val NOTIF_MEETINGS = booleanPreferencesKey("notif_meetings")
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.LANGUAGE])
    }

    val activeCongregationIdFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_CONGREGATION_ID]
    }

    val notificationPrefsFlow: Flow<NotificationPreferences> = context.dataStore.data.map { prefs ->
        NotificationPreferences(
            assignments = prefs[Keys.NOTIF_ASSIGNMENTS] ?: true,
            deadlines = prefs[Keys.NOTIF_DEADLINES] ?: true,
            reports = prefs[Keys.NOTIF_REPORTS] ?: true,
            meetings = prefs[Keys.NOTIF_MEETINGS] ?: true,
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setActiveCongregationId(congregationId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_CONGREGATION_ID] = congregationId }
    }

    suspend fun updateNotificationPrefs(prefs: NotificationPreferences) {
        context.dataStore.edit {
            it[Keys.NOTIF_ASSIGNMENTS] = prefs.assignments
            it[Keys.NOTIF_DEADLINES] = prefs.deadlines
            it[Keys.NOTIF_REPORTS] = prefs.reports
            it[Keys.NOTIF_MEETINGS] = prefs.meetings
        }
    }
}
