package com.multimonitor.secondary.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "secondary_prefs")

/** Lightweight key-value state (Jetpack DataStore). Expanded in later phases. */
@Singleton
class SecondaryPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val monitoringEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[MONITORING] ?: false }

    suspend fun setMonitoringEnabled(enabled: Boolean) {
        context.dataStore.edit { it[MONITORING] = enabled }
    }

    private companion object {
        val MONITORING = booleanPreferencesKey("monitoring_enabled")
    }
}
