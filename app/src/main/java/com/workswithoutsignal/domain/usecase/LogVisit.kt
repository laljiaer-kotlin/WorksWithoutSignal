package com.workswithoutsignal.domain.usecase

import com.workswithoutsignal.domain.model.Visit
import com.workswithoutsignal.domain.repository.VisitRepository
import javax.inject.Inject

class LogVisit @Inject constructor(private val repository: VisitRepository) {
    suspend operator fun invoke(shop: String, outcome: String, note: String, existing: Visit? = null) {
        require(shop.isNotBlank()) { "Shop name is required" }
        repository.save(existing?.copy(shop = shop.trim(), outcome = outcome, note = note.trim(), synced = false)
            ?: Visit(shop = shop.trim(), outcome = outcome, note = note.trim()))
    }
}
