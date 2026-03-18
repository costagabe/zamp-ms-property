package com.costagabe.zamp.property.dto.visit.request

import com.costagabe.zamp.property.entity.enums.VisitStatusEnum
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime
import java.util.UUID

@JvmRecord
data class CreateVisitRequest(
    val buildingId: @NotNull UUID?,
    val clientId: @NotNull UUID?,
    val brokerId: @NotNull UUID?,
    val scheduledAt: @NotNull LocalDateTime?,
    val status: @NotNull VisitStatusEnum?,
    val notes: String?,
    val feedback: String?,
    val rating: Int?
)
