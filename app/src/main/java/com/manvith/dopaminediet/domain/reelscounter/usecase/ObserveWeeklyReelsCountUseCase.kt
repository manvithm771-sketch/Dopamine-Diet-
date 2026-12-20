package com.manvith.dopaminediet.domain.reelscounter.usecase

import com.manvith.dopaminediet.domain.reelscounter.repository.ReelsCounterRepository
import javax.inject.Inject

class ObserveWeeklyReelsCountUseCase @Inject constructor(
    private val repository: ReelsCounterRepository
) {
    operator fun invoke() = repository.observeRecentDays(7)
}
