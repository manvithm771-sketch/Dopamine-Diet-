package com.manvith.dopaminediet.feature.appblocking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manvith.dopaminediet.domain.appblocking.usecase.GetInstalledAppsUseCase
import com.manvith.dopaminediet.domain.appblocking.usecase.GetKeepBlockingSetupCompletedUseCase
import com.manvith.dopaminediet.domain.appblocking.usecase.ObserveBlockedAppsUseCase
import com.manvith.dopaminediet.domain.appblocking.usecase.SetAppBlockedUseCase
import com.manvith.dopaminediet.domain.appblocking.usecase.SetKeepBlockingSetupCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AppBlockingViewModel @Inject constructor(
    private val getInstalledApps: GetInstalledAppsUseCase,
    private val observeBlockedApps: ObserveBlockedAppsUseCase,
    private val setAppBlocked: SetAppBlockedUseCase,
    private val getKeepBlockingSetupCompleted: GetKeepBlockingSetupCompletedUseCase,
    private val setKeepBlockingSetupCompleted: SetKeepBlockingSetupCompletedUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppBlockingUiState())
    val uiState: StateFlow<AppBlockingUiState> = _uiState.asStateFlow()

    init {
        refreshInstalledApps()
        observeSelections()
        loadKeepBlockingSetupStatus()
    }

    private fun observeSelections() {
        viewModelScope.launch {
            observeBlockedApps().collect { packages ->
                _uiState.update { it.copy(blockedPackageNames = packages) }
            }
        }
    }

    private fun loadKeepBlockingSetupStatus() {
        viewModelScope.launch {
            runCatching { getKeepBlockingSetupCompleted() }
                .onSuccess { completed ->
                    _uiState.update { it.copy(keepBlockingSetupCompleted = completed) }
                }
        }
    }

    fun completeKeepBlockingSetup() {
        viewModelScope.launch {
            runCatching { setKeepBlockingSetupCompleted(true) }
                .onSuccess { _uiState.update { it.copy(keepBlockingSetupCompleted = true) } }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "Unable to save setup status.")
                    }
                }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { getInstalledApps() }
                .onSuccess { apps ->
                    _uiState.update {
                        it.copy(isLoading = false, installedApps = apps, errorMessage = null)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Unable to load installed apps."
                        )
                    }
                }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateAccessibilityServiceEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isAccessibilityServiceEnabled = enabled) }
    }

    fun updateSelectedApp(
        packageName: String,
        isBlocked: Boolean,
        durationMillis: Long?
    ) {
        viewModelScope.launch {
            val expiresAtMillis = durationMillis?.let { System.currentTimeMillis() + it }
            runCatching { setAppBlocked(packageName, isBlocked, expiresAtMillis) }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "Unable to save this selection.")
                    }
                }
        }
    }
}
