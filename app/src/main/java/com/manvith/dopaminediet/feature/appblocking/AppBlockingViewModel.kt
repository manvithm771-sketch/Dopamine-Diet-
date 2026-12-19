package com.manvith.dopaminediet.feature.appblocking

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class AppBlockingViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(AppBlockingUiState())
    val uiState: StateFlow<AppBlockingUiState> = _uiState.asStateFlow()

    fun setLoading(isLoading: Boolean) {
        _uiState.update { it.copy(isLoading = isLoading, errorMessage = null) }
    }

    fun updateSelectedApp(packageName: String, isSelected: Boolean) {
        _uiState.update { state ->
            val updatedPackages = state.selectedPackageNames.toMutableSet().apply {
                if (isSelected) add(packageName) else remove(packageName)
            }
            state.copy(selectedPackageNames = updatedPackages)
        }
    }

    fun setError(message: String?) {
        _uiState.update { it.copy(isLoading = false, errorMessage = message) }
    }
}
