package com.costagabe.zamp.property.service

import com.costagabe.zamp.property.dto.address.request.UpdateAddressRequest
import com.costagabe.zamp.property.dto.building.filter.BuildingFilter
import com.costagabe.zamp.property.dto.building.request.CreateBuildingRequest
import com.costagabe.zamp.property.dto.building.request.UpdateBuildingRequest
import com.costagabe.zamp.property.dto.building.response.BuildingResponse
import com.costagabe.zamp.property.dto.common.response.PageResponse
import com.costagabe.zamp.property.dto.photo.request.CreatePhotoRequest
import com.costagabe.zamp.property.dto.photo.request.UpdatePhotoRequest
import com.costagabe.zamp.property.entity.Address
import com.costagabe.zamp.property.entity.Building
import com.costagabe.zamp.property.entity.Photo
import com.costagabe.zamp.property.entity.enums.BuildingStatusEnum
import com.costagabe.zamp.property.exception.ApiException
import com.costagabe.zamp.property.repository.BuildingRepository
import io.quarkus.panache.common.Page
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import org.jboss.logging.Logger
import java.util.UUID

@ApplicationScoped
class BuildingService(private val buildingRepository: BuildingRepository) {
    private val log: Logger = Logger.getLogger(BuildingService::class.java)

    fun findById(id: UUID): BuildingResponse {
        val entity = buildingRepository.findById(id) ?: throw ApiException("Imóvel não encontrado", Response.Status.NOT_FOUND)
        return BuildingResponse.from(entity)!!
    }

    fun listPaged(
        page: Int,
        size: Int,
        filter: BuildingFilter
    ): PageResponse<BuildingResponse> {
        log.debugf("Listando imóveis. Página: %d, Tamanho: %d, Filtro: %s", page, size, filter)

        val (query, paramsMap) = filter.toQuery()
        val panachePage = Page.of(page, size)

        val result = buildingRepository.listPaged(panachePage, query, paramsMap)
        val content = result.list().mapNotNull { BuildingResponse.from(it) }
        val totalElements = result.count()
        val totalPages = result.pageCount()

        log.infof("Imóveis listados com sucesso. Total: %d, TotalPáginas: %d", totalElements, totalPages)

        return PageResponse(
            content = content,
            page = page,
            size = size,
            totalElements = totalElements,
            totalPages = totalPages,
            isFirst = page == 0,
            isLast = page >= totalPages - 1
        )
    }

    @Transactional
    fun create(request: CreateBuildingRequest): BuildingResponse {
        validarFotos(request.photos)

        val address = Address(
            street = request.address?.street,
            neighbourhood = request.address?.neighbourhood,
            city = request.address?.city,
            state = request.address?.state,
            cep = request.address?.cep,
            number = request.address?.number,
            complement = request.address?.complement,
            latitude = request.address?.latitude,
            longitude = request.address?.longitude
        )

        val entity = Building(
            companyId = request.companyId,
            ownerId = request.ownerId,
            capitationDate = request.capitationDate,
            address = address,
            status = request.status ?: BuildingStatusEnum.AVAILABLE,
            propertyType = request.propertyType,
            area = request.area,
            bedrooms = request.bedrooms,
            bathrooms = request.bathrooms,
            parkingSpaces = request.parkingSpaces,
            description = request.description,
            rentValue = request.rentValue,
            saleValue = request.saleValue,
            condominiumFee = request.condominiumFee,
            iptuValue = request.iptuValue,
            photos = mutableSetOf()
        )

        request.photos?.forEach { photoRequest ->
            if (photoRequest != null) {
                entity.photos?.add(createPhoto(photoRequest, entity))
            }
        }

        buildingRepository.persist(entity)
        return BuildingResponse.from(entity)!!
    }

    @Transactional
    fun update(id: UUID, request: UpdateBuildingRequest): BuildingResponse {
        val entity = buildingRepository.findById(id) ?: throw ApiException("Imóvel não encontrado", Response.Status.NOT_FOUND)

        request.companyId?.let { entity.companyId = it }
        request.ownerId?.let { entity.ownerId = it }
        request.capitationDate?.let { entity.capitationDate = it }
        request.status?.let { entity.status = it }
        request.propertyType?.let { entity.propertyType = it }
        request.area?.let { entity.area = it }
        request.bedrooms?.let { entity.bedrooms = it }
        request.bathrooms?.let { entity.bathrooms = it }
        request.parkingSpaces?.let { entity.parkingSpaces = it }
        request.description?.let { entity.description = it }
        request.rentValue?.let { entity.rentValue = it }
        request.saleValue?.let { entity.saleValue = it }
        request.condominiumFee?.let { entity.condominiumFee = it }
        request.iptuValue?.let { entity.iptuValue = it }

        updateAddress(entity, request.address)

        if (request.photos != null) {
            validarFotos(request.photos)
            entity.photos?.clear()
            request.photos.forEach { photoRequest ->
                if (photoRequest != null) {
                    entity.photos?.add(updatePhoto(photoRequest, entity))
                }
            }
        }

        return BuildingResponse.from(entity)!!
    }

    @Transactional
    fun delete(id: UUID) {
        val entity = buildingRepository.findById(id) ?: throw ApiException("Imóvel não encontrado", Response.Status.NOT_FOUND)
        buildingRepository.delete(entity)
    }

    private fun updateAddress(building: Building, request: UpdateAddressRequest?) {
        if (request == null) return
        val address = building.address ?: throw ApiException("Endereço do imóvel não encontrado", Response.Status.NOT_FOUND)
        request.street?.let { address.street = it }
        request.neighbourhood?.let { address.neighbourhood = it }
        request.city?.let { address.city = it }
        request.state?.let { address.state = it }
        request.cep?.let { address.cep = it }
        request.number?.let { address.number = it }
        request.complement?.let { address.complement = it }
        request.latitude?.let { address.latitude = it }
        request.longitude?.let { address.longitude = it }
    }

    private fun validarFotos(fotos: MutableSet<out Any?>?) {
        if (fotos == null) return
        val total = fotos.size
        if (total > 30) {
            throw ApiException("Um imóvel pode ter no máximo 30 fotos", Response.Status.BAD_REQUEST)
        }
        val principais = fotos.count {
            when (it) {
                is CreatePhotoRequest -> it.isMain == true
                is UpdatePhotoRequest -> it.isMain == true
                else -> false
            }
        }
        if (principais > 1) {
            throw ApiException("Apenas uma foto pode ser marcada como principal", Response.Status.BAD_REQUEST)
        }
    }

    private fun createPhoto(request: CreatePhotoRequest, building: Building): Photo {
        val foto = Photo(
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
        return foto
    }

    private fun updatePhoto(request: UpdatePhotoRequest, building: Building): Photo {
        val foto = Photo(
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
        return foto
    }
}
