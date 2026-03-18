package com.costagabe.zamp.property.service

import com.costagabe.zamp.property.dto.propertyvaluation.request.CreatePropertyValuationRequest
import com.costagabe.zamp.property.dto.propertyvaluation.response.PropertyValuationResponse
import com.costagabe.zamp.property.entity.PropertyValuation
import com.costagabe.zamp.property.exception.ApiException
import com.costagabe.zamp.property.repository.BuildingRepository
import com.costagabe.zamp.property.repository.PropertyValuationRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import java.util.UUID

@ApplicationScoped
class PropertyValuationService(
    private val propertyValuationRepository: PropertyValuationRepository,
    private val buildingRepository: BuildingRepository
) {

    fun list(buildingId: UUID): List<PropertyValuationResponse> {
        val list = propertyValuationRepository.list("building.id", buildingId)
        return list.mapNotNull { PropertyValuationResponse.from(it) }
    }

    fun find(buildingId: UUID, id: UUID): PropertyValuationResponse {
        val entity = propertyValuationRepository.find("id = ?1 and building.id = ?2", id, buildingId).firstResult()
            ?: throw ApiException("Avaliação não encontrada para o imóvel", Response.Status.NOT_FOUND)
        return PropertyValuationResponse.from(entity)!!
    }

    @Transactional
    fun create(request: CreatePropertyValuationRequest): PropertyValuationResponse {
        val building = buildingRepository.findById(request.buildingId!!)
            ?: throw ApiException("Imóvel não encontrado", Response.Status.NOT_FOUND)

        val entity = PropertyValuation(
            building = building,
            evaluatorName = request.evaluatorName,
            evaluationDate = request.evaluationDate,
            estimatedValue = request.estimatedValue,
            methodology = request.methodology,
            notes = request.notes
        )

        propertyValuationRepository.persist(entity)
        return PropertyValuationResponse.from(entity)!!
    }
}

