package com.manvith.dopaminediet.domain.shortform.usecase

import com.manvith.dopaminediet.domain.shortform.repository.ReelsCounterRepository
import javax.inject.Inject

class ObserveReelsCountUseCase @Inject constructor(private val repository: ReelsCounterRepository) {
    operator fun invoke() = repository.observeTodayCount()
}
