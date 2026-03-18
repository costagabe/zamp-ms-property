package com.costagabe.zamp.property.service

import com.costagabe.zamp.property.dto.photo.request.CreatePhotoRequest
import com.costagabe.zamp.property.dto.photo.response.PhotoResponse
import com.costagabe.zamp.property.entity.Photo
import com.costagabe.zamp.property.exception.ApiException
import com.costagabe.zamp.property.repository.BuildingRepository
import com.costagabe.zamp.property.repository.PhotoRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import java.util.UUID

@ApplicationScoped
class PhotoService(
    private val photoRepository: PhotoRepository,
    private val buildingRepository: BuildingRepository
) {

    fun list(buildingId: UUID): List<PhotoResponse> {
        val photos = photoRepository.list("building.id", buildingId)
        return photos.mapNotNull { PhotoResponse.from(it) }
    }

    @Transactional
    fun create(buildingId: UUID, request: CreatePhotoRequest): PhotoResponse {
        val building = buildingRepository.findById(buildingId)
            ?: throw ApiException("Imóvel não encontrado", Response.Status.NOT_FOUND)

        val total = photoRepository.count("building.id", buildingId)
        if (total >= 30) {
            throw ApiException("Um imóvel pode ter no máximo 30 fotos", Response.Status.BAD_REQUEST)
        }

        if (request.isMain == true) {
            desmarcarPrincipal(buildingId)
        }

        val entity = Photo(
            building = building,
            contentType = request.contentType,
            size = request.size,
            publicPath = request.publicPath,
            storagePath = request.storagePath,
            bucket = request.bucket,
            filename = request.filename,
            extension = request.extension,
            orderIndex = request.orderIndex,
            main = request.isMain ?: false
        )

        photoRepository.persist(entity)
        return PhotoResponse.from(entity)!!
    }

    @Transactional
    fun delete(buildingId: UUID, photoId: UUID) {
        val photo: Photo = photoRepository.find("id = ?1 and building.id = ?2", photoId, buildingId).firstResult()
            ?: throw ApiException("Foto não encontrada para o imóvel", Response.Status.NOT_FOUND)
        photoRepository.delete(photo)
    }

    @Transactional
    fun setMain(buildingId: UUID, photoId: UUID) {
        val photo: Photo = photoRepository.find("id = ?1 and building.id = ?2", photoId, buildingId).firstResult()
            ?: throw ApiException("Foto não encontrada para o imóvel", Response.Status.NOT_FOUND)
        desmarcarPrincipal(buildingId)
        photo.main = true
    }

    private fun desmarcarPrincipal(buildingId: UUID) {
        val existentes = photoRepository.list("building.id", buildingId)
        existentes.forEach { foto -> foto?.main = false }
    }
}



