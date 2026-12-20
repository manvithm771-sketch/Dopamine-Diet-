package com.manvith.dopaminediet.platform.permission

import android.app.AppOpsManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.Process
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionChecker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appOpsManager: AppOpsManager,
    private val packageManager: PackageManager
) {
    fun check(type: PermissionType): PermissionStatus = when (type) {
        PermissionType.USAGE_ACCESS -> checkUsageAccess()
        PermissionType.ACCESSIBILITY_APP_BLOCKING ->
            checkAccessibility(PermissionConstants.ACCESSIBILITY_SERVICE_APP_BLOCKING)
        PermissionType.ACCESSIBILITY_REELS_COUNTER ->
            checkAccessibility(PermissionConstants.ACCESSIBILITY_SERVICE_REELS_COUNTER)
        PermissionType.NOTIFICATIONS -> checkNotifications()
        PermissionType.VPN_SERVICE ->
            if (VpnService.prepare(context) == null) PermissionStatus.GRANTED
            else PermissionStatus.REQUIRES_SETTINGS
        PermissionType.FOREGROUND_SERVICE -> checkForegroundServiceDeclaration()
        // Launcher-intent <queries> is package visibility, not a runtime permission.
        PermissionType.INSTALLED_APPS_VISIBILITY -> PermissionStatus.NOT_REQUIRED
    }

    private fun checkUsageAccess(): PermissionStatus {
        @Suppress("DEPRECATION")
        val allowed = appOpsManager.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        ) == AppOpsManager.MODE_ALLOWED
        return if (allowed) PermissionStatus.GRANTED else PermissionStatus.REQUIRES_SETTINGS
    }

    private fun checkAccessibility(serviceClassName: String): PermissionStatus {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()
        val component = ComponentName(context.packageName, serviceClassName).flattenToString()
        val enabled = enabledServices.split(':').any { it.equals(component, ignoreCase = true) }
        return if (enabled) PermissionStatus.GRANTED else PermissionStatus.REQUIRES_SETTINGS
    }

    private fun checkNotifications(): PermissionStatus {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return PermissionStatus.GRANTED
        }
        val granted = context.checkSelfPermission(
            PermissionConstants.PERMISSION_POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        return if (granted) PermissionStatus.GRANTED else PermissionStatus.DENIED
    }

    private fun checkForegroundServiceDeclaration(): PermissionStatus {
        val requested = try {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
                .requestedPermissions.orEmpty().toSet()
        } catch (_: PackageManager.NameNotFoundException) {
            return PermissionStatus.UNAVAILABLE
        }

        val baseDeclared = PermissionConstants.PERMISSION_FOREGROUND_SERVICE in requested
        val specialUseDeclared = Build.VERSION.SDK_INT < 34 ||
            PermissionConstants.PERMISSION_FOREGROUND_SERVICE_SPECIAL_USE in requested

        return if (baseDeclared && specialUseDeclared) {
            PermissionStatus.GRANTED
        } else {
            PermissionStatus.UNAVAILABLE
        }
    }
}
