package com.workswithoutsignal.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.workswithoutsignal.domain.model.Visit

@Entity(tableName = "visits")
data class VisitEntity(
    @PrimaryKey val id: String,
    val shop: String,
    val outcome: String,
    val note: String,
    val createdAt: Long,
    val synced: Boolean,
) {
    fun toDomain() = Visit(id, shop, outcome, note, createdAt, synced)

    companion object {
        fun fromDomain(visit: Visit) = VisitEntity(
            visit.id, visit.shop, visit.outcome, visit.note, visit.createdAt, visit.synced
        )
    }
}
