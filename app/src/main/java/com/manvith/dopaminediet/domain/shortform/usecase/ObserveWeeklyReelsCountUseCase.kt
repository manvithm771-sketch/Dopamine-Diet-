package com.manvith.dopaminediet.domain.shortform.usecase

import com.manvith.dopaminediet.domain.shortform.repository.ReelsCounterRepository
import javax.inject.Inject

class ObserveWeeklyReelsCountUseCase @Inject constructor(
    private val repository: ReelsCounterRepository
) {
    operator fun invoke() = repository.observeRecentDays(7)
}
