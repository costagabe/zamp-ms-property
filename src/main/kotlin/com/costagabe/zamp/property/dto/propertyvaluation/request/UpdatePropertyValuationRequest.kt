package com.costagabe.zamp.property.dto.propertyvaluation.request

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@JvmRecord
data class UpdatePropertyValuationRequest(
    val buildingId: UUID?,
    val evaluatorName: String?,
    val evaluationDate: LocalDate?,
    val estimatedValue: BigDecimal?,
    val methodology: String?,
    val notes: String?
)
