package com.costagabe.zamp.property.controller

import com.costagabe.zamp.auth.config.auth.HasRole
import com.costagabe.zamp.property.dto.building.filter.BuildingFilter
import com.costagabe.zamp.property.dto.building.request.CreateBuildingRequest
import com.costagabe.zamp.property.dto.building.request.UpdateBuildingRequest
import com.costagabe.zamp.property.dto.building.response.BuildingResponse
import com.costagabe.zamp.property.dto.common.response.PageResponse
import com.costagabe.zamp.property.entity.enums.PropertyTypeEnum
import com.costagabe.zamp.property.service.BuildingService
import jakarta.validation.Valid
import jakarta.ws.rs.BeanParam
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.DELETE
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.PUT
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import java.math.BigDecimal
import java.util.UUID

@Path("/buildings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class BuildingController(private val buildingService: BuildingService) {

    @GET
    @HasRole("ADMIN", "EMPLOYEE", "CLIENT")
    fun list(
        @BeanParam filter: BuildingFilter,
        @QueryParam("page") page: Int?,
        @QueryParam("size") size: Int?
    ): PageResponse<BuildingResponse> {
        val currentPage = page ?: 0
        val currentSize = size ?: 20
        return buildingService.listPaged(currentPage, currentSize, filter)
    }

    @GET
    @Path("/{id}")
    @HasRole("ADMIN", "EMPLOYEE", "CLIENT")
    fun find(@PathParam("id") id: UUID): BuildingResponse = buildingService.findById(id)

    @POST
    @HasRole("ADMIN", "EMPLOYEE")
    fun create(@Valid request: CreateBuildingRequest): BuildingResponse = buildingService.create(request)

    @PUT
    @Path("/{id}")
    @HasRole("ADMIN", "EMPLOYEE")
    fun update(@PathParam("id") id: UUID, @Valid request: UpdateBuildingRequest): BuildingResponse =
        buildingService.update(id, request)

    @DELETE
    @Path("/{id}")
    @HasRole("ADMIN")
    fun delete(@PathParam("id") id: UUID) {
        buildingService.delete(id)
    }
}
