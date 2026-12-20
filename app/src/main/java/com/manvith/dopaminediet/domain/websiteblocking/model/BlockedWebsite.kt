package com.manvith.dopaminediet.domain.websiteblocking.model

data class BlockedWebsite(val domain: String, val includeSubdomains: Boolean = true) {
    fun matches(host: String): Boolean = host.equals(domain, true) ||
        (includeSubdomains && host.endsWith(".$domain", true))
}
