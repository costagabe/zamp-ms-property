package com.costagabe.zamp.property.service

import com.costagabe.zamp.property.dto.keyhandover.request.CreateKeyHandoverRequest
import com.costagabe.zamp.property.dto.keyhandover.request.KeyHandoverStatusRequest
import com.costagabe.zamp.property.dto.keyhandover.request.KeyHandoverPhotosRequest
import com.costagabe.zamp.property.dto.keyhandover.request.UpdateKeyHandoverRequest
import com.costagabe.zamp.property.dto.keyhandover.response.KeyHandoverResponse
import com.costagabe.zamp.property.entity.KeyHandover
import com.costagabe.zamp.property.entity.enums.KeyHandoverTypeEnum
import com.costagabe.zamp.property.exception.ApiException
import com.costagabe.zamp.property.repository.BuildingRepository
import com.costagabe.zamp.property.repository.KeyHandoverRepository
import com.costagabe.zamp.property.repository.PhotoRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import java.util.UUID

@ApplicationScoped
class KeyHandoverService(
    private val keyHandoverRepository: KeyHandoverRepository,
    private val buildingRepository: BuildingRepository,
    private val photoRepository: PhotoRepository
) {

    fun list(): List<KeyHandoverResponse> = keyHandoverRepository.listAll().mapNotNull { KeyHandoverResponse.from(it) }

    fun findById(id: UUID): KeyHandoverResponse {
        val entity = keyHandoverRepository.findById(id) ?: throw ApiException("Vistoria não encontrada", Response.Status.NOT_FOUND)
        return KeyHandoverResponse.from(entity)!!
    }

    @Transactional
    fun create(request: CreateKeyHandoverRequest): KeyHandoverResponse {
        val building = buildingRepository.findById(request.buildingId!!)
            ?: throw ApiException("Imóvel não encontrado", Response.Status.NOT_FOUND)

        if (request.type == KeyHandoverTypeEnum.CHECK_OUT) {
            validarCheckOut(request.contractId!!)
        }

        val entity = KeyHandover(
            building = building,
            contractId = request.contractId,
            type = request.type,
            inspectionDate = request.inspectionDate,
            status = request.status,
            checklist = request.checklist ?: mutableMapOf(),
            observations = request.observations,
            photos = findPhotos(building.id, request.photoIds),
            signedByTenant = request.signedByTenant,
            signedByOwner = request.signedByOwner
        )

        keyHandoverRepository.persist(entity)
        return KeyHandoverResponse.from(entity)!!
    }

    @Transactional
    fun update(id: UUID, request: UpdateKeyHandoverRequest): KeyHandoverResponse {
        val entity = keyHandoverRepository.findById(id) ?: throw ApiException("Vistoria não encontrada", Response.Status.NOT_FOUND)

        request.buildingId?.let {
            val building = buildingRepository.findById(it) ?: throw ApiException("Imóvel não encontrado", Response.Status.NOT_FOUND)
            entity.building = building
        }

        request.contractId?.let { entity.contractId = it }
        request.type?.let { novoTipo ->
            val contratoParaValidar = request.contractId ?: entity.contractId
                ?: throw ApiException("Contrato é obrigatório para CHECK_OUT", Response.Status.BAD_REQUEST)
            if (novoTipo == KeyHandoverTypeEnum.CHECK_OUT) {
                validarCheckOut(contratoParaValidar)
            }
            entity.type = novoTipo
        }
        request.inspectionDate?.let { entity.inspectionDate = it }
        request.status?.let { entity.status = it }
        request.checklist?.let { entity.checklist = it }
        request.observations?.let { entity.observations = it }
        request.signedByTenant?.let { entity.signedByTenant = it }
        request.signedByOwner?.let { entity.signedByOwner = it }

        if (request.photoIds != null) {
            val buildingId = entity.building?.id ?: throw ApiException("Imóvel não encontrado", Response.Status.NOT_FOUND)
            entity.photos = findPhotos(buildingId, request.photoIds)
        }

        return KeyHandoverResponse.from(entity)!!
    }

    @Transactional
    fun updateStatus(id: UUID, request: KeyHandoverStatusRequest): KeyHandoverResponse {
        val entity = keyHandoverRepository.findById(id) ?: throw ApiException("Vistoria não encontrada", Response.Status.NOT_FOUND)
        entity.status = request.status
        return KeyHandoverResponse.from(entity)!!
    }

    @Transactional
    fun updatePhotos(id: UUID, request: KeyHandoverPhotosRequest): KeyHandoverResponse {
        val entity = keyHandoverRepository.findById(id) ?: throw ApiException("Vistoria não encontrada", Response.Status.NOT_FOUND)
        val buildingId = entity.building?.id ?: throw ApiException("Imóvel não encontrado", Response.Status.NOT_FOUND)
        entity.photos = findPhotos(buildingId, request.photoIds?.toMutableSet())
        return KeyHandoverResponse.from(entity)!!
    }

    private fun validarCheckOut(contractId: UUID) {
        val existeCheckIn = keyHandoverRepository.find(
            "contractId = ?1 and type = ?2",
            contractId,
            KeyHandoverTypeEnum.CHECK_IN
        ).count() > 0

        if (!existeCheckIn) {
            throw ApiException("CHECK_OUT exige CHECK_IN prévio para o contrato", Response.Status.CONFLICT)
        }
    }

    private fun findPhotos(buildingId: UUID, fotoIds: MutableSet<UUID?>?): MutableSet<com.costagabe.zamp.property.entity.Photo?> {
        val lista = mutableSetOf<com.costagabe.zamp.property.entity.Photo?>()
        fotoIds?.forEach { id ->
            if (id != null) {
                val foto = photoRepository.find("id = ?1 and building.id = ?2", id, buildingId).firstResult()
                    ?: throw ApiException("Foto informada não pertence ao imóvel", Response.Status.BAD_REQUEST)
                lista.add(foto)
            }
        }
        return lista
    }
}



