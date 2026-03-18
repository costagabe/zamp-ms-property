package com.costagabe.zamp.property.dto.visit.request

import com.costagabe.zamp.property.entity.enums.VisitStatusEnum
import jakarta.validation.constraints.NotNull

@JvmRecord
data class VisitStatusRequest(
    val status: @NotNull VisitStatusEnum?
)

