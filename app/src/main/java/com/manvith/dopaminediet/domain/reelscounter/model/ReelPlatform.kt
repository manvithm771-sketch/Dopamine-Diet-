package com.manvith.dopaminediet.domain.reelscounter.model

enum class ReelPlatform(val displayName: String, val packageName: String) {
    INSTAGRAM("Instagram", "com.instagram.android"),
    YOUTUBE("YouTube", "com.google.android.youtube"),
    FACEBOOK("Facebook", "com.facebook.katana");

    companion object {
        fun fromPackageName(packageName: String): ReelPlatform? =
            entries.firstOrNull { it.packageName == packageName }
    }
}
