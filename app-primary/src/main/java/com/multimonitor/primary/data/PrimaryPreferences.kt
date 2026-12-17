package com.multimonitor.primary.data

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "primary_prefs")

/** Lightweight key-value state (Jetpack DataStore). Expanded in later phases. */
@Singleton
class PrimaryPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val lastSyncAt: Flow<Long?> =
        context.dataStore.data.map { it[LAST_SYNC] }

    suspend fun setLastSyncAt(epochMs: Long) {
        context.dataStore.edit { it[LAST_SYNC] = epochMs }
    }

    private companion object {
        val LAST_SYNC = longPreferencesKey("last_sync_at")
    }
}
