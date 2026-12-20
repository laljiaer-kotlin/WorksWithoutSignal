package com.workswithoutsignal.domain.usecase

import com.workswithoutsignal.domain.repository.VisitRepository
import javax.inject.Inject

class GetServerVisits @Inject constructor(private val repository: VisitRepository) {
    suspend operator fun invoke() = repository.getServerVisits()
}
