package com.manvith.dopaminediet.feature.shortformblocking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manvith.dopaminediet.domain.shortformblocking.reels.usecase.ObserveReelsBlockingSettingsUseCase
import com.manvith.dopaminediet.domain.shortformblocking.reels.usecase.UpdateReelsBlockingSettingsUseCase
import com.manvith.dopaminediet.domain.shortform.model.ReelPlatform
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ReelsBlockingViewModel @Inject constructor(
    observeSettings: ObserveReelsBlockingSettingsUseCase,
    private val updateSettings: UpdateReelsBlockingSettingsUseCase
) : ViewModel() {
    val uiState = observeSettings()
        .map { settings -> ReelsBlockingUiState(settings = settings, isLoading = false) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            ReelsBlockingUiState(isLoading = true)
        )

    fun setEnabled(enabled: Boolean) {
        viewModelScope.launch {
            updateSettings(
                uiState.value.settings.copy(
                    isEnabled = enabled,
                    protectedPlatforms = if (enabled) {
                        setOf(ReelPlatform.INSTAGRAM, ReelPlatform.FACEBOOK)
                    } else {
                        emptySet()
                    }
                )
            )
        }
    }
}
