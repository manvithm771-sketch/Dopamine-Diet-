package com.manvith.dopaminediet.platform.permission

/** Current availability of a capability; not every capability uses a runtime prompt. */
enum class PermissionStatus {
    GRANTED,
    DENIED,
    REQUIRES_SETTINGS,
    NOT_REQUIRED,
    UNAVAILABLE
}
