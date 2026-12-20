package com.manvith.dopaminediet.domain.reelscounter.usecase

import com.manvith.dopaminediet.domain.reelscounter.repository.ReelsCounterRepository
import javax.inject.Inject

class ObserveReelsCountUseCase @Inject constructor(private val repository: ReelsCounterRepository) {
    operator fun invoke() = repository.observeTodayCount()
}
