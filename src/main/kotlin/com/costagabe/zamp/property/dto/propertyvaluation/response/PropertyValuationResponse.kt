package com.costagabe.zamp.property.dto.propertyvaluation.response

import com.costagabe.zamp.property.entity.PropertyValuation
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@JvmRecord
data class PropertyValuationResponse(
    val id: UUID?,
    val buildingId: UUID?,
    val evaluatorName: String?,
    val evaluationDate: LocalDate?,
    val estimatedValue: BigDecimal?,
    val methodology: String?,
    val notes: String?
) {
    companion object {
        fun from(valuation: PropertyValuation?): PropertyValuationResponse? {
            if (valuation == null) {
                return null
            }
            return PropertyValuationResponse(
                valuation.id,
                valuation.building?.id,
                valuation.evaluatorName,
                valuation.evaluationDate,
                valuation.estimatedValue,
                valuation.methodology,
                valuation.notes
            )
        }
    }
}
