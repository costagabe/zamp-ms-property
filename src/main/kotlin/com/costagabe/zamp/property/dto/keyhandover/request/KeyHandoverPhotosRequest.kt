package com.costagabe.zamp.property.dto.keyhandover.request

import jakarta.validation.constraints.NotEmpty
import java.util.UUID

@JvmRecord
data class KeyHandoverPhotosRequest(
    val photoIds: @NotEmpty Set<UUID?>?
)

