package com.costagabe.zamp.property.controller

import com.costagabe.zamp.auth.config.auth.HasRole
import com.costagabe.zamp.property.dto.propertyvaluation.request.CreatePropertyValuationRequest
import com.costagabe.zamp.property.dto.propertyvaluation.response.PropertyValuationResponse
import com.costagabe.zamp.property.service.PropertyValuationService
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import java.util.UUID

@Path("/buildings/{buildingId}/valuations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class PropertyValuationController(private val propertyValuationService: PropertyValuationService) {

    @GET
    @HasRole("ADMIN", "EMPLOYEE")
    fun list(@PathParam("buildingId") buildingId: UUID): List<PropertyValuationResponse> =
        propertyValuationService.list(buildingId)

    @GET
    @Path("/{id}")
    @HasRole("ADMIN", "EMPLOYEE")
    fun find(@PathParam("buildingId") buildingId: UUID, @PathParam("id") id: UUID): PropertyValuationResponse =
        propertyValuationService.find(buildingId, id)

    @POST
    @HasRole("ADMIN", "EMPLOYEE")
    fun create(@PathParam("buildingId") buildingId: UUID, @Valid request: CreatePropertyValuationRequest): PropertyValuationResponse {
        val payload = request.copy(buildingId = buildingId)
        return propertyValuationService.create(payload)
    }
}
