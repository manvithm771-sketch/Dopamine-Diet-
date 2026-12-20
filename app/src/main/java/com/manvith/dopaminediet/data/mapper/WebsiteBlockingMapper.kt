package com.manvith.dopaminediet.data.mapper

import com.manvith.dopaminediet.domain.websiteblocking.model.BlockedWebsite

/**
 * Converts persisted website domains into sorted domain models.
 * The current persistence format stores domains only, so the domain model's
 * includeSubdomains default remains true when data is restored.
 */
fun Set<String>.toBlockedWebsites(): List<BlockedWebsite> =
    sorted().map(::BlockedWebsite)

/**
 * Extracts the persisted domain value from a website domain model.
 */
fun BlockedWebsite.toStorageDomain(): String = domain
