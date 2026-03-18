package com.costagabe.zamp.property.dto.keyhandover.response

import com.costagabe.zamp.property.entity.KeyHandover
import com.costagabe.zamp.property.entity.Photo
import com.costagabe.zamp.property.entity.enums.KeyHandoverStatusEnum
import com.costagabe.zamp.property.entity.enums.KeyHandoverTypeEnum
import java.time.LocalDate
import java.util.UUID
import java.util.stream.Collectors

@JvmRecord
data class KeyHandoverResponse(
    val id: UUID?,
    val buildingId: UUID?,
    val contractId: UUID?,
    val type: KeyHandoverTypeEnum?,
    val inspectionDate: LocalDate?,
    val status: KeyHandoverStatusEnum?,
    val checklist: MutableMap<String?, Any?>?,
    val observations: String?,
    val photoIds: MutableSet<UUID?>?,
    val signedByTenant: Boolean?,
    val signedByOwner: Boolean?
) {
    companion object {
        fun from(keyHandover: KeyHandover?): KeyHandoverResponse? {
            if (keyHandover == null) {
                return null
            }
            return KeyHandoverResponse(
                keyHandover.id,
                keyHandover.building?.id,
                keyHandover.contractId,
                keyHandover.type,
                keyHandover.inspectionDate,
                keyHandover.status,
                keyHandover.checklist,
                keyHandover.observations,
                keyHandover.photos?.mapNotNull { it?.id }?.toMutableSet() ?: mutableSetOf(),
                keyHandover.signedByTenant,
                keyHandover.signedByOwner
            )
        }
    }
}
