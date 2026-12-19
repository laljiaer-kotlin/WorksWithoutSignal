package com.workswithoutsignal.domain.usecase

import com.workswithoutsignal.domain.repository.VisitRepository
import javax.inject.Inject

class RetryVisitSync @Inject constructor(private val repository: VisitRepository) {
    operator fun invoke() = repository.scheduleSync()
}
