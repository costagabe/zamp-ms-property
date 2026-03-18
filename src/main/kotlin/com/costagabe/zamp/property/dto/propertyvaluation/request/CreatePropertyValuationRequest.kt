package com.costagabe.zamp.property.dto.propertyvaluation.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@JvmRecord
data class CreatePropertyValuationRequest(
    val buildingId: @NotNull UUID?,
    val evaluatorName: @NotBlank String?,
    val evaluationDate: @NotNull LocalDate?,
    val estimatedValue: @NotNull BigDecimal?,
    val methodology: String?,
    val notes: String?
)
