package com.costagabe.zamp.property.dto.keyhandover.request

import com.costagabe.zamp.property.entity.enums.KeyHandoverStatusEnum
import jakarta.validation.constraints.NotNull

@JvmRecord
data class KeyHandoverStatusRequest(
    val status: @NotNull KeyHandoverStatusEnum?
)

