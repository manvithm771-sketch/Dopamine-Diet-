package com.manvith.dopaminediet.feature.screentime.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manvith.dopaminediet.domain.usage.repository.UsageRepository
import com.manvith.dopaminediet.domain.usage.usecase.GetTodayUsageUseCase
import com.manvith.dopaminediet.platform.usage.UsageStatsDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ScreenTimeViewModel @Inject constructor(
    private val repository: UsageRepository,
    private val getTodayUsage: GetTodayUsageUseCase,
    private val usageStatsDataSource: UsageStatsDataSource
) : ViewModel() {
    private val _uiState = MutableStateFlow(ScreenTimeUiState())
    val uiState: StateFlow<ScreenTimeUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            val access = repository.hasUsageAccess()
            if (!access) {
                _uiState.value = ScreenTimeUiState(
                    isLoading = false,
                    hasUsageAccess = false
                )
                return@launch
            }
            _uiState.value = _uiState.value.copy(isLoading = true, hasUsageAccess = true, errorMessage = null)
            runCatching { getTodayUsage() }
                .onSuccess { summary ->
                    _uiState.value = ScreenTimeUiState(
                        isLoading = false,
                        hasUsageAccess = true,
                        totalUsageMillis = summary.totalForegroundTimeMillis,
                        mostUsedApps = summary.apps
                    )
                }
                .onFailure { error ->
                    _uiState.value = ScreenTimeUiState(
                        isLoading = false,
                        hasUsageAccess = true,
                        errorMessage = error.message ?: "Unable to read app usage."
                    )
                }
        }
    }

    fun openUsageAccessSettings() = usageStatsDataSource.openUsageAccessSettings()
}
