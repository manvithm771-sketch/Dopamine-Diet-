package com.manvith.dopaminediet.domain.shortform.usecase

import com.manvith.dopaminediet.domain.shortform.repository.ReelsCounterRepository
import javax.inject.Inject

class GetReelsCountUseCase @Inject constructor(private val repository: ReelsCounterRepository) {
    suspend operator fun invoke() = repository.getTodayCount()
}
