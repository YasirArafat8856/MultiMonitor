package com.multimonitor.secondary.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.multimonitor.common.di.IoDispatcher
import com.multimonitor.pairing.PairingManager
import com.multimonitor.secondary.data.SecondaryPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class StatusUiState(val statusLine: String = "Not paired — Phase 1 scaffold")

/**
 * Exercises the cross-module DI graph end to end: PairingManager (core-pairing),
 * an @IoDispatcher (core-common) and DataStore are all injected by Hilt.
 */
@HiltViewModel
class StatusViewModel @Inject constructor(
    private val pairingManager: PairingManager,
    @IoDispatcher private val io: CoroutineDispatcher,
    prefs: SecondaryPreferences,
) : ViewModel() {

    val state: StateFlow<StatusUiState> =
        prefs.monitoringEnabled
            .map { enabled ->
                StatusUiState(if (enabled) "Monitoring ON (scaffold)" else "Not paired — Phase 1 scaffold")
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatusUiState())
}
