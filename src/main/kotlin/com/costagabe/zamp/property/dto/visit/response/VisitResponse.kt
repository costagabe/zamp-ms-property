package com.costagabe.zamp.property.dto.visit.response

import com.costagabe.zamp.property.entity.Visit
import com.costagabe.zamp.property.entity.enums.VisitStatusEnum
import java.time.LocalDateTime
import java.util.UUID

@JvmRecord
data class VisitResponse(
    val id: UUID?,
    val buildingId: UUID?,
    val clientId: UUID?,
    val brokerId: UUID?,
    val scheduledAt: LocalDateTime?,
    val status: VisitStatusEnum?,
    val notes: String?,
    val feedback: String?,
    val rating: Int?
) {
    companion object {
        fun from(visit: Visit?): VisitResponse? {
            if (visit == null) {
                return null
            }
            return VisitResponse(
                visit.id,
                visit.building?.id,
                visit.clientId,
                visit.brokerId,
                visit.scheduledAt,
                visit.status,
                visit.notes,
                visit.feedback,
                visit.rating
            )
        }
    }
}
