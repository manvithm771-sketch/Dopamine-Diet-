package com.manvith.dopaminediet.platform.shortform

/**
 * Describes what the accessibility signal can safely establish.
 *
 * A scroll event in a supported app is only evidence of a feed interaction;
 * it does not prove that a short-form video was displayed or watched.
 */
enum class ContentType {
    SHORT_FORM_FEED_INTERACTION,
    OTHER,
    UNKNOWN
}
