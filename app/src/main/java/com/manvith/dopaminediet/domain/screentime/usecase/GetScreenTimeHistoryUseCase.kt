package com.manvith.dopaminediet.domain.screentime.usecase

import com.manvith.dopaminediet.domain.screentime.model.ScreenTimeSummary
import com.manvith.dopaminediet.domain.screentime.repository.ScreenTimeRepository
import java.util.Calendar
import javax.inject.Inject

class GetScreenTimeHistoryUseCase @Inject constructor(
    private val repository: ScreenTimeRepository
) {
    suspend operator fun invoke(days: Int = 7): List<ScreenTimeSummary> {
        require(days in 1..30) { "History range must be between 1 and 30 days." }
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStart = calendar.timeInMillis
        return (days - 1 downTo 0).map { offset ->
            val start = todayStart - offset * 24L * 60L * 60L * 1000L
            val end = if (offset == 0) System.currentTimeMillis()
                else start + 24L * 60L * 60L * 1000L
            repository.getUsageForDay(start, end)
        }
    }
}
