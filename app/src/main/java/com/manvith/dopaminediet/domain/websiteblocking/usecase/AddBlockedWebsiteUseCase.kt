package com.manvith.dopaminediet.domain.websiteblocking.usecase

import com.manvith.dopaminediet.domain.websiteblocking.model.BlockedWebsite
import com.manvith.dopaminediet.domain.websiteblocking.repository.WebsiteBlockingRepository
import java.net.URI
import javax.inject.Inject

class AddBlockedWebsiteUseCase @Inject constructor(private val repository: WebsiteBlockingRepository) {
    suspend operator fun invoke(rawInput: String): Result<Unit> {
        val candidate = rawInput.trim().lowercase()
            .removePrefix("https://").removePrefix("http://")
            .substringBefore('/').substringBefore('?').substringBefore('#')
            .removePrefix("www.").trimEnd('.')
        val domain = runCatching { URI("https://$candidate").host?.lowercase() }.getOrNull()
        val labels = domain?.split('.')
        val valid = domain != null && domain == candidate && domain.length <= 253 &&
            labels != null && labels.size >= 2 && labels.all { label ->
                label.length in 1..63 &&
                    label.firstOrNull()?.isLetterOrDigit() == true &&
                    label.lastOrNull()?.isLetterOrDigit() == true &&
                    label.all { it.isLetterOrDigit() || it == '-' }
            }
        if (!valid) return Result.failure(IllegalArgumentException("Enter a valid domain, such as example.com."))
        return runCatching { repository.addWebsite(BlockedWebsite(domain!!)) }
    }
}
