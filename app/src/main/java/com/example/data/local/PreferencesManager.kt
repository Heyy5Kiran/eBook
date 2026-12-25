package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.NotificationPrefs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chakrir_bazar_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val API_BASE_URL = stringPreferencesKey("api_base_url")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_ROLE = stringPreferencesKey("user_role")
        val IS_AUTHENTICATED = booleanPreferencesKey("is_authenticated")
        val IS_OFFLINE_DEMO = booleanPreferencesKey("is_offline_demo")
        val NOTIF_GOVT = booleanPreferencesKey("notif_govt")
        val NOTIF_BANK = booleanPreferencesKey("notif_bank")
        val NOTIF_NGO = booleanPreferencesKey("notif_ngo")
        val NOTIF_PDF = booleanPreferencesKey("notif_pdf")
        val NOTIF_DEADLINE = booleanPreferencesKey("notif_deadline")
        val NOTIF_ANNOUNCE = booleanPreferencesKey("notif_announce")
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        if (prefs[Keys.LANGUAGE] == AppLanguage.BN.code) AppLanguage.BN else AppLanguage.EN
    }

    val apiBaseUrlFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.API_BASE_URL].orEmpty()
    }

    val darkModeFlow: Flow<Boolean?> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE]
    }

    val notificationPrefsFlow: Flow<NotificationPrefs> = context.dataStore.data.map { prefs ->
        NotificationPrefs(
            governmentJobs = prefs[Keys.NOTIF_GOVT] ?: true,
            bankJobs = prefs[Keys.NOTIF_BANK] ?: true,
            ngoJobs = prefs[Keys.NOTIF_NGO] ?: true,
            newPdfs = prefs[Keys.NOTIF_PDF] ?: true,
            deadlineReminders = prefs[Keys.NOTIF_DEADLINE] ?: true,
            announcements = prefs[Keys.NOTIF_ANNOUNCE] ?: true,
        )
    }

    val userSnapshotFlow: Flow<SavedUserProfile?> = context.dataStore.data.map { prefs ->
        if (prefs[Keys.IS_AUTHENTICATED] == true) {
            SavedUserProfile(
                userId = prefs[Keys.USER_ID] ?: "local-user",
                fullName = prefs[Keys.USER_NAME] ?: "Job Seeker",
                email = prefs[Keys.USER_EMAIL] ?: "",
                role = prefs[Keys.USER_ROLE] ?: "user",
                isOfflineDemo = prefs[Keys.IS_OFFLINE_DEMO] ?: false
            )
        } else null
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setApiBaseUrl(url: String) {
        context.dataStore.edit { it[Keys.API_BASE_URL] = url.trim().trimEnd('/') }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setNotificationPrefs(prefs: NotificationPrefs) {
        context.dataStore.edit {
            it[Keys.NOTIF_GOVT] = prefs.governmentJobs
            it[Keys.NOTIF_BANK] = prefs.bankJobs
            it[Keys.NOTIF_NGO] = prefs.ngoJobs
            it[Keys.NOTIF_PDF] = prefs.newPdfs
            it[Keys.NOTIF_DEADLINE] = prefs.deadlineReminders
            it[Keys.NOTIF_ANNOUNCE] = prefs.announcements
        }
    }

    suspend fun saveUserProfile(profile: SavedUserProfile) {
        context.dataStore.edit {
            it[Keys.IS_AUTHENTICATED] = true
            it[Keys.USER_ID] = profile.userId
            it[Keys.USER_NAME] = profile.fullName
            it[Keys.USER_EMAIL] = profile.email
            it[Keys.USER_ROLE] = profile.role
            it[Keys.IS_OFFLINE_DEMO] = profile.isOfflineDemo
        }
    }

    suspend fun clearUserProfile() {
        context.dataStore.edit {
            it[Keys.IS_AUTHENTICATED] = false
            it.remove(Keys.USER_ID)
            it.remove(Keys.USER_NAME)
            it.remove(Keys.USER_EMAIL)
            it.remove(Keys.USER_ROLE)
            it.remove(Keys.IS_OFFLINE_DEMO)
        }
    }
}

data class SavedUserProfile(
    val userId: String,
    val fullName: String,
    val email: String,
    val role: String,
    val isOfflineDemo: Boolean
)
