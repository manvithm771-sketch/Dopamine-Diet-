package com.manvith.dopaminediet.feature.screentime

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manvith.dopaminediet.domain.screentime.repository.ScreenTimeRepository
import com.manvith.dopaminediet.domain.screentime.usecase.GetAppUsageUseCase
import com.manvith.dopaminediet.domain.screentime.usecase.GetScreenTimeHistoryUseCase
import com.manvith.dopaminediet.domain.screentime.usecase.GetTodayScreenTimeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ScreenTimeViewModel @Inject constructor(
    private val repository: ScreenTimeRepository,
    private val getTodayScreenTime: GetTodayScreenTimeUseCase,
    private val getAppUsage: GetAppUsageUseCase,
    private val getScreenTimeHistory: GetScreenTimeHistoryUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ScreenTimeUiState())
    val uiState: StateFlow<ScreenTimeUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            if (!repository.hasUsageAccess()) {
                _uiState.value = ScreenTimeUiState(isLoading = false, hasUsageAccess = false)
                return@launch
            }
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                hasUsageAccess = true,
                errorMessage = null
            )
            runCatching {
                val today = getTodayScreenTime()
                val apps = getAppUsage()
                val history = getScreenTimeHistory()
                Triple(today, apps, history)
            }.onSuccess { (today, apps, history) ->
                _uiState.value = ScreenTimeUiState(
                    isLoading = false,
                    hasUsageAccess = true,
                    totalUsageMillis = today.totalForegroundTimeMillis,
                    mostUsedApps = apps,
                    history = history
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = error.message ?: "Unable to read screen-time data."
                )
            }
        }
    }

    fun openUsageAccessSettings() = repository.openUsageAccessSettings()
}
