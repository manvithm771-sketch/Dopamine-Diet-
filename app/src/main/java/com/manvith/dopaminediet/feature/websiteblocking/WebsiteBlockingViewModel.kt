package com.manvith.dopaminediet.feature.websiteblocking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manvith.dopaminediet.domain.websiteblocking.repository.WebsiteBlockingRepository
import com.manvith.dopaminediet.domain.websiteblocking.usecase.AddBlockedWebsiteUseCase
import com.manvith.dopaminediet.domain.websiteblocking.usecase.GetBlockedWebsitesUseCase
import com.manvith.dopaminediet.domain.websiteblocking.usecase.RemoveBlockedWebsiteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class WebsiteBlockingViewModel @Inject constructor(
    getBlockedWebsites: GetBlockedWebsitesUseCase,
    private val addBlockedWebsite: AddBlockedWebsiteUseCase,
    private val removeBlockedWebsite: RemoveBlockedWebsiteUseCase,
    repository: WebsiteBlockingRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(WebsiteBlockingUiState())
    val uiState: StateFlow<WebsiteBlockingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getBlockedWebsites().collect { list -> _uiState.update { it.copy(websites = list) } }
        }
        viewModelScope.launch {
            repository.observeProtectionActive().collect { active ->
                _uiState.update { it.copy(isProtectionActive = active) }
            }
        }
    }

    fun updateDomainInput(value: String) {
        _uiState.update { it.copy(domainInput = value, errorMessage = null) }
    }

    fun addWebsite() {
        val input = _uiState.value.domainInput
        if (input.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Enter a website domain first.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = addBlockedWebsite(input)
            _uiState.update {
                it.copy(
                    isSaving = false,
                    domainInput = if (result.isSuccess) "" else it.domainInput,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun removeWebsite(domain: String) {
        viewModelScope.launch {
            runCatching { removeBlockedWebsite(domain) }.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message ?: "Could not remove this domain.") }
            }
        }
    }
}
