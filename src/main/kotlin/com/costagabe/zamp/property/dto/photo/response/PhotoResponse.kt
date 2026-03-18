package com.costagabe.zamp.property.dto.photo.response

import com.costagabe.zamp.property.entity.Photo
import java.util.UUID

@JvmRecord
data class PhotoResponse(
    val id: UUID?,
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
) {
    companion object {
        fun from(photo: Photo?): PhotoResponse? {
            if (photo == null) {
                return null
            }
            return PhotoResponse(
                photo.id,
                photo.building?.id,
                photo.contentType,
                photo.size,
                photo.publicPath,
                photo.storagePath,
                photo.bucket,
                photo.filename,
                photo.extension,
                photo.orderIndex,
                photo.main
            )
        }
    }
}
