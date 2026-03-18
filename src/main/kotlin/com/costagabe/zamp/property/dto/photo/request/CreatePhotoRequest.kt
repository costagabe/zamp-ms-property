package com.costagabe.zamp.property.dto.photo.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.util.UUID

@JvmRecord
data class CreatePhotoRequest(
    val buildingId: UUID?,
    val contentType: @NotBlank String?,
    val size: @NotNull Long?,
    val publicPath: @NotBlank String?,
    val storagePath: @NotBlank String?,
    val bucket: @NotBlank String?,
    val filename: @NotBlank String?,
    val extension: @NotBlank String?,
    val orderIndex: Int?,
    val isMain: Boolean?
)
