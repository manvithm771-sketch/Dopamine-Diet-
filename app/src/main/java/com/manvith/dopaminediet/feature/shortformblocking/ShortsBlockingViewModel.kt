package com.manvith.dopaminediet.feature.shortformblocking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manvith.dopaminediet.domain.shortformblocking.shorts.usecase.ObserveShortsBlockingSettingsUseCase
import com.manvith.dopaminediet.domain.shortformblocking.shorts.usecase.UpdateShortsBlockingSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ShortsBlockingViewModel @Inject constructor(
    observeSettings: ObserveShortsBlockingSettingsUseCase,
    private val updateSettings: UpdateShortsBlockingSettingsUseCase
) : ViewModel() {
    val uiState = observeSettings()
        .map { settings -> ShortsBlockingUiState(settings = settings, isLoading = false) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            ShortsBlockingUiState(isLoading = true)
        )

    fun setEnabled(enabled: Boolean) {
        viewModelScope.launch {
            updateSettings(uiState.value.settings.copy(isEnabled = enabled))
        }
    }
}
