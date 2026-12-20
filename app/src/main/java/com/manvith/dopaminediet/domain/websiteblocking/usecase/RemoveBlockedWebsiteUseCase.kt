package com.manvith.dopaminediet.domain.websiteblocking.usecase

import com.manvith.dopaminediet.domain.websiteblocking.repository.WebsiteBlockingRepository
import javax.inject.Inject

class RemoveBlockedWebsiteUseCase @Inject constructor(private val repository: WebsiteBlockingRepository) {
    suspend operator fun invoke(domain: String) = repository.removeWebsite(domain)
}
