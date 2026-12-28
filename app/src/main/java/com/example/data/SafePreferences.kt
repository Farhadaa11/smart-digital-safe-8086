package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.safeDataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_safe_8086_prefs")

class SafePreferences(private val context: Context) {

    companion object {
        private val KEY_STORED_PIN = stringPreferencesKey("stored_pin")
        private val KEY_IS_MUTED = booleanPreferencesKey("is_muted")
        private val KEY_TEST_RESULTS = stringPreferencesKey("test_results_map")
    }

    val storedPinFlow: Flow<String> = context.safeDataStore.data.map { prefs ->
        prefs[KEY_STORED_PIN]?.takeIf { it.length == 4 && it.all(Char::isDigit) } ?: "1234"
    }

    val isMutedFlow: Flow<Boolean> = context.safeDataStore.data.map { prefs ->
        prefs[KEY_IS_MUTED] ?: false
    }

    val testResultsFlow: Flow<Map<Int, TestStatus>> = context.safeDataStore.data.map { prefs ->
        val raw = prefs[KEY_TEST_RESULTS].orEmpty()
        if (raw.isBlank()) return@map emptyMap()
        raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val id = parts[0].toIntOrNull()
                val status = runCatching { TestStatus.valueOf(parts[1]) }.getOrNull()
                if (id != null && status != null) id to status else null
            } else null
        }.toMap()
    }

    suspend fun savePin(newPin: String) {
        context.safeDataStore.edit { prefs ->
            prefs[KEY_STORED_PIN] = newPin
        }
    }

    suspend fun saveMuted(muted: Boolean) {
        context.safeDataStore.edit { prefs ->
            prefs[KEY_IS_MUTED] = muted
        }
    }

    suspend fun saveTestStatus(testId: Int, status: TestStatus, currentMap: Map<Int, TestStatus>) {
        val updated = currentMap.toMutableMap()
        if (status == TestStatus.NOT_RUN) {
            updated.remove(testId)
        } else {
            updated[testId] = status
        }
        val serialized = updated.entries.joinToString(",") { "${it.key}:${it.value.name}" }
        context.safeDataStore.edit { prefs ->
            prefs[KEY_TEST_RESULTS] = serialized
        }
    }

    suspend fun clearAllTestStatuses() {
        context.safeDataStore.edit { prefs ->
            prefs.remove(KEY_TEST_RESULTS)
        }
    }
}
