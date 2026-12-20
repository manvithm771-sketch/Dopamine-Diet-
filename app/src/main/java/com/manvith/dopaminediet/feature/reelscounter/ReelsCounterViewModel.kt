package com.manvith.dopaminediet.feature.reelscounter

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manvith.dopaminediet.domain.reelscounter.usecase.GetReelsCountUseCase
import com.manvith.dopaminediet.domain.reelscounter.usecase.ObserveReelsCountUseCase
import com.manvith.dopaminediet.domain.reelscounter.usecase.ResetReelsCountUseCase
import com.manvith.dopaminediet.domain.reelscounter.usecase.ObserveWeeklyReelsCountUseCase
import com.manvith.dopaminediet.platform.reelscounter.ReelsDetectionAccessibilityService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class ReelsCounterViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getReelsCount: GetReelsCountUseCase,
    private val observeReelsCount: ObserveReelsCountUseCase,
    private val resetReelsCount: ResetReelsCountUseCase,
    private val observeWeeklyReelsCount: ObserveWeeklyReelsCountUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReelsCounterUiState())
    val uiState: StateFlow<ReelsCounterUiState> = _uiState.asStateFlow()

    init {
        refreshPermissionStatus()
        viewModelScope.launch {
            observeWeeklyReelsCount()
                .catch { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Unable to load weekly history."
                    )
                }
                .collect { history ->
                    _uiState.value = _uiState.value.copy(weeklyHistory = history)
                }
        }
        viewModelScope.launch {
            observeReelsCount()
                .onEach { summary ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, summary = summary, errorMessage = null
                    )
                }
                .catch { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Unable to load today's count."
                    )
                }
                .collect { }
        }
    }

    fun refreshPermissionStatus() {
        val expected = ComponentName(context, ReelsDetectionAccessibilityService::class.java)
        val enabled = Settings.Secure.getString(
            context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty().split(':').any {
            it.equals(expected.flattenToString(), ignoreCase = true)
        }
        _uiState.value = _uiState.value.copy(isAccessibilityEnabled = enabled)
    }

    fun openAccessibilitySettings() {
        context.startActivity(
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun resetToday() {
        viewModelScope.launch {
            runCatching { resetReelsCount() }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = error.message ?: "Unable to reset today's count."
                )
            }
        }
    }

    fun reload() {
        viewModelScope.launch {
            runCatching { getReelsCount() }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = error.message ?: "Unable to refresh today's count."
                )
            }
            refreshPermissionStatus()
        }
    }
}
