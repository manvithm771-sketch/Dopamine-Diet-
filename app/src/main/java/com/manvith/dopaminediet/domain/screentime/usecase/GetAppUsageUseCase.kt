package com.manvith.dopaminediet.domain.screentime.usecase

import com.manvith.dopaminediet.domain.screentime.repository.ScreenTimeRepository
import java.util.Calendar
import javax.inject.Inject

class GetAppUsageUseCase @Inject constructor(
    private val repository: ScreenTimeRepository
) {
    suspend operator fun invoke(): List<com.manvith.dopaminediet.domain.screentime.model.AppUsage> {
        val start = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return repository.getUsageForDay(start, System.currentTimeMillis()).apps
    }
}
