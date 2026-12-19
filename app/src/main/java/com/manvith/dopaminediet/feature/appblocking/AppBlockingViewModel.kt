package com.manvith.dopaminediet.feature.appblocking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manvith.dopaminediet.domain.appblocking.usecase.GetInstalledAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AppBlockingViewModel @Inject constructor(
    private val getInstalledApps: GetInstalledAppsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(AppBlockingUiState())
    val uiState: StateFlow<AppBlockingUiState> = _uiState.asStateFlow()

    init { refreshInstalledApps() }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { getInstalledApps() }
                .onSuccess { apps ->
                    _uiState.update { it.copy(isLoading = false, installedApps = apps, errorMessage = null) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Unable to load installed apps.")
                    }
                }
        }
    }

    fun updateSelectedApp(packageName: String, isSelected: Boolean) {
        _uiState.update { state ->
            val updated = state.selectedPackageNames.toMutableSet().apply {
                if (isSelected) add(packageName) else remove(packageName)
            }
            state.copy(selectedPackageNames = updated)
        }
    }
}
