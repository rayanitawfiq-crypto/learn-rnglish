package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DailyGoalPace
import com.example.model.NativeLanguage
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "fluentpath_prefs"
)

class PreferencesRepository(private val context: Context) {

    private val langKey = stringPreferencesKey("native_language")
    private val themeKey = stringPreferencesKey("theme_mode")
    private val dailyGoalXpKey = intPreferencesKey("daily_goal_xp")
    private val pendingPlacementKey = booleanPreferencesKey("pending_placement_after_auth")
    private val hapticsKey = booleanPreferencesKey("haptics_enabled")
    private val soundKey = booleanPreferencesKey("sound_fx_enabled")
    private val phonicsPracticedKey = stringSetPreferencesKey("phonics_practiced_ids")

    val selectedLanguage: Flow<NativeLanguage> = context.appPreferencesDataStore.data.map { prefs ->
        NativeLanguage.fromCode(prefs[langKey])
    }

    val selectedTheme: Flow<ThemeMode> = context.appPreferencesDataStore.data.map { prefs ->
        ThemeMode.fromCode(prefs[themeKey])
    }

    val dailyGoalPace: Flow<DailyGoalPace> = context.appPreferencesDataStore.data.map { prefs ->
        DailyGoalPace.fromXp(prefs[dailyGoalXpKey] ?: DailyGoalPace.REGULAR.xpPerDay)
    }

    val pendingPlacementAfterAuth: Flow<Boolean> = context.appPreferencesDataStore.data.map { prefs ->
        prefs[pendingPlacementKey] ?: false
    }

    val hapticsEnabled: Flow<Boolean> = context.appPreferencesDataStore.data.map { prefs ->
        prefs[hapticsKey] ?: true
    }

    val soundFxEnabled: Flow<Boolean> = context.appPreferencesDataStore.data.map { prefs ->
        prefs[soundKey] ?: true
    }

    val practicedPhonicsIds: Flow<Set<String>> = context.appPreferencesDataStore.data.map { prefs ->
        prefs[phonicsPracticedKey] ?: emptySet()
    }

    suspend fun setLanguage(language: NativeLanguage) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[langKey] = language.code
        }
    }

    suspend fun setTheme(themeMode: ThemeMode) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[themeKey] = themeMode.code
        }
    }

    suspend fun setDailyGoalPace(pace: DailyGoalPace) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[dailyGoalXpKey] = pace.xpPerDay
        }
    }

    suspend fun setPendingPlacementAfterAuth(pending: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[pendingPlacementKey] = pending
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[hapticsKey] = enabled
        }
    }

    suspend fun setSoundFxEnabled(enabled: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[soundKey] = enabled
        }
    }

    suspend fun markPhonicsPracticed(soundId: String) {
        context.appPreferencesDataStore.edit { prefs ->
            val current = prefs[phonicsPracticedKey] ?: emptySet()
            prefs[phonicsPracticedKey] = current + soundId
        }
    }

    fun observeVipTutorUsedSecondsToday(userId: String): Flow<Int> {
        val dayKey = stringPreferencesKey("vip_tutor_day_$userId")
        val secKey = intPreferencesKey("vip_tutor_seconds_$userId")
        return context.appPreferencesDataStore.data.map { prefs ->
            val today = currentLocalDayString()
            if (prefs[dayKey] == today) {
                (prefs[secKey] ?: 0).coerceAtLeast(0)
            } else {
                0
            }
        }
    }

    suspend fun addVipTutorUsedSeconds(userId: String, deltaSeconds: Int, maxDailySeconds: Int) {
        if (deltaSeconds <= 0) return
        val dayKey = stringPreferencesKey("vip_tutor_day_$userId")
        val secKey = intPreferencesKey("vip_tutor_seconds_$userId")
        val today = currentLocalDayString()
        context.appPreferencesDataStore.edit { prefs ->
            val existing = if (prefs[dayKey] == today) prefs[secKey] ?: 0 else 0
            prefs[dayKey] = today
            prefs[secKey] = (existing + deltaSeconds).coerceIn(0, maxDailySeconds)
        }
    }

    private fun currentLocalDayString(): String {
        val formatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        return formatter.format(java.util.Date())
    }
}

