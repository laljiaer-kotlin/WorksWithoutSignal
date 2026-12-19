package com.workswithoutsignal.domain.usecase

import com.workswithoutsignal.domain.repository.VisitRepository
import javax.inject.Inject

class DeleteVisit @Inject constructor(private val repository: VisitRepository) {
    suspend operator fun invoke(visitId: String) = repository.delete(visitId)
}
