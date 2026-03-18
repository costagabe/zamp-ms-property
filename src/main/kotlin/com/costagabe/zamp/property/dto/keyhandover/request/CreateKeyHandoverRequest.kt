package com.costagabe.zamp.property.dto.keyhandover.request

import com.costagabe.zamp.property.entity.enums.KeyHandoverStatusEnum
import com.costagabe.zamp.property.entity.enums.KeyHandoverTypeEnum
import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.util.UUID

@JvmRecord
data class CreateKeyHandoverRequest(
    val buildingId: @NotNull UUID?,
    val contractId: @NotNull UUID?,
    val type: @NotNull KeyHandoverTypeEnum?,
    val inspectionDate: @NotNull LocalDate?,
    val status: @NotNull KeyHandoverStatusEnum?,
    val checklist: MutableMap<String?, Any?>?,
    val observations: String?,
    val photoIds: MutableSet<UUID?>?,
    val signedByTenant: Boolean?,
    val signedByOwner: Boolean?
)
