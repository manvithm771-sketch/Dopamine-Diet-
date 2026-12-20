package com.manvith.dopaminediet.domain.websiteblocking.usecase

import com.manvith.dopaminediet.domain.websiteblocking.repository.WebsiteBlockingRepository
import javax.inject.Inject

class GetBlockedWebsitesUseCase @Inject constructor(private val repository: WebsiteBlockingRepository) {
    operator fun invoke() = repository.observeBlockedWebsites()
}
