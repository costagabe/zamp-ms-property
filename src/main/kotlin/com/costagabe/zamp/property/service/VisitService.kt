package com.costagabe.zamp.property.service

import com.costagabe.zamp.property.dto.common.response.PageResponse
import com.costagabe.zamp.property.dto.visit.filter.VisitFilter
import com.costagabe.zamp.property.dto.visit.request.CreateVisitRequest
import com.costagabe.zamp.property.dto.visit.request.UpdateVisitRequest
import com.costagabe.zamp.property.dto.visit.request.VisitFeedbackRequest
import com.costagabe.zamp.property.dto.visit.request.VisitStatusRequest
import com.costagabe.zamp.property.dto.visit.response.VisitResponse
import com.costagabe.zamp.property.entity.Visit
import com.costagabe.zamp.property.entity.enums.BuildingStatusEnum
import com.costagabe.zamp.property.entity.enums.VisitStatusEnum
import com.costagabe.zamp.property.exception.ApiException
import com.costagabe.zamp.property.repository.BuildingRepository
import com.costagabe.zamp.property.repository.VisitRepository
import io.quarkus.panache.common.Page
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import org.jboss.logging.Logger
import java.time.LocalDateTime
import java.util.UUID

@ApplicationScoped
class VisitService(
    private val visitRepository: VisitRepository,
    private val buildingRepository: BuildingRepository
) {
    private val log: Logger = Logger.getLogger(VisitService::class.java)

    fun findById(id: UUID): VisitResponse {
        val entity = visitRepository.findById(id) ?: throw ApiException("Visita não encontrada", Response.Status.NOT_FOUND)
        return VisitResponse.from(entity)!!
    }

    fun listPaged(page: Int, size: Int, filter: VisitFilter): PageResponse<VisitResponse> {
        log.debugf("Listando visitas. Página: %d, Tamanho: %d, Filtro: %s", page, size, filter)

        val (query, params) = filter.toQuery()
        val panachePage = Page.of(page, size)

        val result = visitRepository.listPaged(panachePage, query, params)
        val content = result.list().mapNotNull { VisitResponse.from(it) }
        val totalElements = result.count()
        val totalPages = result.pageCount()

        log.infof("Visitas listadas com sucesso. Total: %d, TotalPáginas: %d", totalElements, totalPages)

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
    fun create(request: CreateVisitRequest): VisitResponse {
        val building = buildingRepository.findById(request.buildingId!!)
            ?: throw ApiException("Imóvel não encontrado", Response.Status.NOT_FOUND)
        if (building.status == BuildingStatusEnum.INACTIVE) {
            throw ApiException("Não é possível agendar visita para imóvel inativo", Response.Status.CONFLICT)
        }

        checkScheduleConflict(building.id, request.scheduledAt!!)

        val entity = Visit(
            building = building,
            clientId = request.clientId,
            brokerId = request.brokerId,
            scheduledAt = request.scheduledAt,
            status = request.status ?: VisitStatusEnum.SCHEDULED,
            notes = request.notes,
            feedback = request.feedback,
            rating = request.rating
        )

        visitRepository.persist(entity)
        return VisitResponse.from(entity)!!
    }

    @Transactional
    fun update(id: UUID, request: UpdateVisitRequest): VisitResponse {
        val entity = visitRepository.findById(id) ?: throw ApiException("Visita não encontrada", Response.Status.NOT_FOUND)

        request.buildingId?.let {
            val building = buildingRepository.findById(it) ?: throw ApiException("Imóvel não encontrado", Response.Status.NOT_FOUND)
            if (building.status == BuildingStatusEnum.INACTIVE) {
                throw ApiException("Não é possível agendar visita para imóvel inativo", Response.Status.CONFLICT)
            }
            entity.building = building
        }

        request.scheduledAt?.let {
            checkScheduleConflict(entity.building?.id, it)
            entity.scheduledAt = it
        }

        request.clientId?.let { entity.clientId = it }
        request.brokerId?.let { entity.brokerId = it }
        request.status?.let { entity.status = it }
        request.notes?.let { entity.notes = it }
        request.feedback?.let { entity.feedback = it }
        request.rating?.let { entity.rating = it }

        return VisitResponse.from(entity)!!
    }

    @Transactional
    fun updateStatus(id: UUID, request: VisitStatusRequest): VisitResponse {
        val entity = visitRepository.findById(id) ?: throw ApiException("Visita não encontrada", Response.Status.NOT_FOUND)
        entity.status = request.status
        return VisitResponse.from(entity)!!
    }

    @Transactional
    fun registerFeedback(id: UUID, request: VisitFeedbackRequest): VisitResponse {
        val entity = visitRepository.findById(id) ?: throw ApiException("Visita não encontrada", Response.Status.NOT_FOUND)
        entity.feedback = request.feedback
        entity.rating = request.rating
        entity.status = VisitStatusEnum.DONE
        return VisitResponse.from(entity)!!
    }

    private fun checkScheduleConflict(buildingId: UUID?, dateTime: LocalDateTime) {
        if (buildingId == null) return
        val startWindow = dateTime.minusHours(1)
        val endWindow = dateTime.plusHours(1)
        val conflicts = visitRepository.find(
            "building.id = ?1 and scheduledAt between ?2 and ?3 and status in (?4, ?5)",
            buildingId,
            startWindow,
            endWindow,
            VisitStatusEnum.SCHEDULED,
            VisitStatusEnum.CONFIRMED
        ).count()

        if (conflicts > 0) {
            throw ApiException("Já existe visita agendada no intervalo de 1h para este imóvel", Response.Status.CONFLICT)
        }
    }
}
