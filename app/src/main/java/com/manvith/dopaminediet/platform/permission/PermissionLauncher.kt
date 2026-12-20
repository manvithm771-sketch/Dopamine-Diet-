package com.manvith.dopaminediet.platform.permission

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionLauncher @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /** Opens the relevant system settings page. Returns false when no page applies. */
    fun openSettings(type: PermissionType): Boolean {
        val intent = when (type) {
            PermissionType.USAGE_ACCESS ->
                Intent(PermissionConstants.ACTION_USAGE_ACCESS_SETTINGS)
            PermissionType.ACCESSIBILITY_APP_BLOCKING,
            PermissionType.ACCESSIBILITY_REELS_COUNTER ->
                Intent(PermissionConstants.ACTION_ACCESSIBILITY_SETTINGS)
            PermissionType.NOTIFICATIONS ->
                Intent(PermissionConstants.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(PermissionConstants.EXTRA_APP_PACKAGE, context.packageName)
                }
            PermissionType.FOREGROUND_SERVICE,
            PermissionType.INSTALLED_APPS_VISIBILITY -> return false
        }

        return try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Exception) {
            false
        }
    }

    /** Requests Android 13+ notification permission from an Activity. */
    fun requestNotifications(activity: Activity, requestCode: Int): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        ActivityCompat.requestPermissions(
            activity,
            arrayOf(PermissionConstants.PERMISSION_POST_NOTIFICATIONS),
            requestCode
        )
        return true
    }
}
