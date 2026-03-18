package com.costagabe.zamp.property.dto.keyhandover.request

import com.costagabe.zamp.property.entity.enums.KeyHandoverStatusEnum
import com.costagabe.zamp.property.entity.enums.KeyHandoverTypeEnum
import java.time.LocalDate
import java.util.UUID

@JvmRecord
data class UpdateKeyHandoverRequest(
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
)
