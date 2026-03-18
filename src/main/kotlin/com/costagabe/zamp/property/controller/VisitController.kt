package com.costagabe.zamp.property.controller

import com.costagabe.zamp.auth.config.auth.HasRole
import com.costagabe.zamp.property.dto.visit.filter.VisitFilter
import com.costagabe.zamp.property.dto.visit.request.CreateVisitRequest
import com.costagabe.zamp.property.dto.visit.request.UpdateVisitRequest
import com.costagabe.zamp.property.dto.visit.request.VisitFeedbackRequest
import com.costagabe.zamp.property.dto.visit.request.VisitStatusRequest
import com.costagabe.zamp.property.dto.visit.response.VisitResponse
import com.costagabe.zamp.property.dto.common.response.PageResponse
import com.costagabe.zamp.property.entity.enums.VisitStatusEnum
import com.costagabe.zamp.property.service.VisitService
import jakarta.validation.Valid
import jakarta.ws.rs.BeanParam
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.PUT
import jakarta.ws.rs.PATCH
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import java.util.UUID

@Path("/visits")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class VisitController(private val visitService: VisitService) {

    @GET
    @HasRole("ADMIN", "EMPLOYEE", "CLIENT")
    fun list(
        @BeanParam filter: VisitFilter,
        @QueryParam("page") page: Int?,
        @QueryParam("size") size: Int?
    ): PageResponse<VisitResponse> {
        val currentPage = page ?: 0
        val currentSize = size ?: 20
        return visitService.listPaged(currentPage, currentSize, filter)
    }

    @GET
    @Path("/{id}")
    @HasRole("ADMIN", "EMPLOYEE", "CLIENT")
    fun find(@PathParam("id") id: UUID): VisitResponse = visitService.findById(id)

    @POST
    @HasRole("ADMIN", "EMPLOYEE", "CLIENT")
    fun create(@Valid request: CreateVisitRequest): VisitResponse = visitService.create(request)

    @PUT
    @Path("/{id}")
    @HasRole("ADMIN", "EMPLOYEE", "CLIENT")
    fun update(@PathParam("id") id: UUID, @Valid request: UpdateVisitRequest): VisitResponse = visitService.update(id, request)

    @PATCH
    @Path("/{id}/status")
    @HasRole("ADMIN", "EMPLOYEE", "CLIENT")
    fun updateStatus(@PathParam("id") id: UUID, @Valid request: VisitStatusRequest): VisitResponse =
        visitService.updateStatus(id, request)

    @POST
    @Path("/{id}/feedback")
    @HasRole("ADMIN", "EMPLOYEE", "CLIENT")
    fun registerFeedback(@PathParam("id") id: UUID, @Valid request: VisitFeedbackRequest): VisitResponse =
        visitService.registerFeedback(id, request)
}
