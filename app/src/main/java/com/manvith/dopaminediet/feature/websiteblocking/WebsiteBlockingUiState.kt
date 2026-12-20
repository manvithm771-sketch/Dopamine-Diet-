package com.manvith.dopaminediet.feature.websiteblocking

import com.manvith.dopaminediet.domain.websiteblocking.model.BlockedWebsite

data class WebsiteBlockingUiState(
    val websites: List<BlockedWebsite> = emptyList(),
    val domainInput: String = "",
    val isProtectionActive: Boolean = false,
    val errorMessage: String? = null,
    val isSaving: Boolean = false
)
