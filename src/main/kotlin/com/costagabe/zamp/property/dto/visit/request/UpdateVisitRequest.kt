package com.costagabe.zamp.property.dto.visit.request

import com.costagabe.zamp.property.entity.enums.VisitStatusEnum
import java.time.LocalDateTime
import java.util.UUID

@JvmRecord
data class UpdateVisitRequest(
    val buildingId: UUID?,
    val clientId: UUID?,
    val brokerId: UUID?,
    val scheduledAt: LocalDateTime?,
    val status: VisitStatusEnum?,
    val notes: String?,
    val feedback: String?,
    val rating: Int?
)
