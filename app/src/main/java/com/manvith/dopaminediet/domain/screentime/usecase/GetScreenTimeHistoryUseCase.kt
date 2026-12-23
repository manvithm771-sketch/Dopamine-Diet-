package com.manvith.dopaminediet.domain.screentime.usecase

import com.manvith.dopaminediet.domain.screentime.model.ScreenTimeSummary
import com.manvith.dopaminediet.domain.screentime.repository.ScreenTimeRepository
import java.util.Calendar
import javax.inject.Inject

class GetScreenTimeHistoryUseCase @Inject constructor(
    private val repository: ScreenTimeRepository
) {
    suspend operator fun invoke(days: Int = 30): List<ScreenTimeSummary> {
        require(days in 1..30) { "History range must be between 1 and 30 days." }

        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return (days - 1 downTo 0).map { offset ->
            val dayStart = (todayStart.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val dayEnd = (dayStart.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, 1)
            }.timeInMillis
            val end = if (offset == 0) {
                System.currentTimeMillis().coerceAtLeast(dayStart.timeInMillis)
            } else {
                dayEnd
            }
            repository.getUsageForDay(dayStart.timeInMillis, end)
        }
    }
}
