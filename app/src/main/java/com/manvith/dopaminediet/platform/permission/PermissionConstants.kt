package com.manvith.dopaminediet.platform.permission

object PermissionConstants {
    const val ACTION_USAGE_ACCESS_SETTINGS = "android.settings.USAGE_ACCESS_SETTINGS"
    const val ACTION_ACCESSIBILITY_SETTINGS = "android.settings.ACCESSIBILITY_SETTINGS"
    const val ACTION_APP_NOTIFICATION_SETTINGS = "android.settings.APP_NOTIFICATION_SETTINGS"
    const val EXTRA_APP_PACKAGE = "android.provider.extra.APP_PACKAGE"

    const val PERMISSION_POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS"
    const val PERMISSION_FOREGROUND_SERVICE = "android.permission.FOREGROUND_SERVICE"
    const val PERMISSION_FOREGROUND_SERVICE_SPECIAL_USE =
        "android.permission.FOREGROUND_SERVICE_SPECIAL_USE"

    const val ACCESSIBILITY_SERVICE_APP_BLOCKING =
        "com.manvith.dopaminediet.platform.appblocking.AppBlockingAccessibilityService"
    const val ACCESSIBILITY_SERVICE_REELS_COUNTER =
        "com.manvith.dopaminediet.platform.reelscounter.ReelsDetectionAccessibilityService"
}
