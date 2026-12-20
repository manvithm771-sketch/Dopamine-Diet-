package com.manvith.dopaminediet.domain.reelscounter.usecase

import com.manvith.dopaminediet.domain.reelscounter.repository.ReelsCounterRepository
import javax.inject.Inject

class GetReelsCountUseCase @Inject constructor(private val repository: ReelsCounterRepository) {
    suspend operator fun invoke() = repository.getTodayCount()
}
