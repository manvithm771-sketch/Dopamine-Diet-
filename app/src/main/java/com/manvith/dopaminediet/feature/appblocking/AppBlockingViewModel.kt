package com.manvith.dopaminediet.feature.appblocking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manvith.dopaminediet.domain.appblocking.usecase.GetInstalledAppsUseCase
import com.manvith.dopaminediet.domain.appblocking.usecase.ObserveBlockedAppsUseCase
import com.manvith.dopaminediet.domain.appblocking.usecase.SetAppBlockedUseCase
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
    private val setAppBlocked: SetAppBlockedUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppBlockingUiState())
    val uiState: StateFlow<AppBlockingUiState> = _uiState.asStateFlow()

    init {
        refreshInstalledApps()
        observeSelections()
    }

    private fun observeSelections() {
        viewModelScope.launch {
            observeBlockedApps().collect { packages ->
                _uiState.update { it.copy(blockedPackageNames = packages) }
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

    fun updateSelectedApp(packageName: String, isBlocked: Boolean) {
        viewModelScope.launch {
            runCatching { setAppBlocked(packageName, isBlocked) }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "Unable to save this selection.")
                    }
                }
        }
    }
}
