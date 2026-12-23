package com.manvith.dopaminediet.platform.applimits

import com.manvith.dopaminediet.domain.applimits.usecase.GetAppLimitsUseCase
import com.manvith.dopaminediet.platform.screentime.ScreenTimeDataSource
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Evaluates whether an app has exhausted its configured daily foreground-time limit.
 *
 * This class does not launch or close apps. The accessibility service remains
 * responsible for enforcing the decision.
 */
@Singleton
class AppLimitEnforcer @Inject constructor(
    private val getAppLimits: GetAppLimitsUseCase,
    private val screenTimeDataSource: ScreenTimeDataSource
) {
    suspend fun hasReachedLimit(packageName: String): Boolean {
        if (packageName.isBlank() || !screenTimeDataSource.hasUsageAccess()) {
            return false
        }

        val limit = getAppLimits().firstOrNull { it.packageName == packageName }
            ?: return false

        val now = System.currentTimeMillis()
        val startOfDay = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val usedMillis = screenTimeDataSource.queryUsage(startOfDay, now)
            .firstOrNull { it.packageName == packageName }
            ?.foregroundTimeMillis
            ?: 0L

        return usedMillis >= limit.limitSeconds * 1_000L
    }
}
