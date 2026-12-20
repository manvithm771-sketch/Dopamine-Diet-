package com.manvith.dopaminediet.platform.permission

import android.app.Activity
import javax.inject.Inject
import javax.inject.Singleton

/** Single entry point for checking and directing users to Android access settings. */
@Singleton
class PermissionManager @Inject constructor(
    private val checker: PermissionChecker,
    private val launcher: PermissionLauncher
) {
    fun check(type: PermissionType): PermissionStatus = checker.check(type)

    fun openSettings(type: PermissionType): Boolean = launcher.openSettings(type)

    fun requestNotifications(activity: Activity, requestCode: Int): Boolean =
        launcher.requestNotifications(activity, requestCode)
}
