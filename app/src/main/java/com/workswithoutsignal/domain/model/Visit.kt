package com.workswithoutsignal.domain.model

import java.util.UUID

data class Visit(
    val id: String = UUID.randomUUID().toString(),
    val shop: String,
    val outcome: String,
    val note: String,
    val createdAt: Long = System.currentTimeMillis(),
    val synced: Boolean = false,
)
