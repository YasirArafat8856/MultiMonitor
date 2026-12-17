package com.multimonitor.primary.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.multimonitor.common.di.DefaultDispatcher
import com.multimonitor.crypto.KeystoreManager
import com.multimonitor.primary.data.PrimaryPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DashboardUiState(val statusLine: String = "No device paired — Phase 1 scaffold")

/**
 * Exercises the cross-module DI graph: KeystoreManager (core-crypto),
 * a @DefaultDispatcher (core-common) and DataStore are injected by Hilt.
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val keystoreManager: KeystoreManager,
    @DefaultDispatcher private val default: CoroutineDispatcher,
    prefs: PrimaryPreferences,
) : ViewModel() {

    val state: StateFlow<DashboardUiState> =
        prefs.lastSyncAt
            .map { last ->
                DashboardUiState(
                    if (last == null) "No device paired — Phase 1 scaffold"
                    else "Last sync at $last",
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())
}
