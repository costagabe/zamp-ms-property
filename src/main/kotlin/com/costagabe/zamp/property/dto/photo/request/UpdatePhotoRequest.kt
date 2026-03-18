package com.costagabe.zamp.property.dto.photo.request

import java.util.UUID

@JvmRecord
data class UpdatePhotoRequest(
    val buildingId: UUID?,
    val contentType: String?,
    val size: Long?,
    val publicPath: String?,
    val storagePath: String?,
    val bucket: String?,
    val filename: String?,
    val extension: String?,
    val orderIndex: Int?,
    val isMain: Boolean?
)
