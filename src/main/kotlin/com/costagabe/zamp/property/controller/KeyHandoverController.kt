package com.costagabe.zamp.property.controller

import com.costagabe.zamp.auth.config.auth.HasRole
import com.costagabe.zamp.property.dto.keyhandover.request.CreateKeyHandoverRequest
import com.costagabe.zamp.property.dto.keyhandover.request.KeyHandoverPhotosRequest
import com.costagabe.zamp.property.dto.keyhandover.request.KeyHandoverStatusRequest
import com.costagabe.zamp.property.dto.keyhandover.request.UpdateKeyHandoverRequest
import com.costagabe.zamp.property.dto.keyhandover.response.KeyHandoverResponse
import com.costagabe.zamp.property.service.KeyHandoverService
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.PUT
import jakarta.ws.rs.PATCH
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import java.util.UUID

@Path("/key-handovers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class KeyHandoverController(private val keyHandoverService: KeyHandoverService) {

    @GET
    @HasRole("ADMIN", "EMPLOYEE")
    fun list(): List<KeyHandoverResponse> = keyHandoverService.list()

    @GET
    @Path("/{id}")
    @HasRole("ADMIN", "EMPLOYEE")
    fun find(@PathParam("id") id: UUID): KeyHandoverResponse = keyHandoverService.findById(id)

    @POST
    @HasRole("ADMIN", "EMPLOYEE")
    fun create(@Valid request: CreateKeyHandoverRequest): KeyHandoverResponse = keyHandoverService.create(request)

    @PUT
    @Path("/{id}")
    @HasRole("ADMIN", "EMPLOYEE")
    fun update(@PathParam("id") id: UUID, @Valid request: UpdateKeyHandoverRequest): KeyHandoverResponse =
        keyHandoverService.update(id, request)

    @PATCH
    @Path("/{id}/status")
    @HasRole("ADMIN", "EMPLOYEE")
    fun updateStatus(@PathParam("id") id: UUID, @Valid request: KeyHandoverStatusRequest): KeyHandoverResponse =
        keyHandoverService.updateStatus(id, request)

    @POST
    @Path("/{id}/photos")
    @HasRole("ADMIN", "EMPLOYEE")
    fun updatePhotos(@PathParam("id") id: UUID, @Valid request: KeyHandoverPhotosRequest): KeyHandoverResponse =
        keyHandoverService.updatePhotos(id, request)
}
