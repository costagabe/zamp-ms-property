package com.costagabe.zamp.property.controller

import com.costagabe.zamp.auth.config.auth.HasRole
import com.costagabe.zamp.property.dto.photo.request.CreatePhotoRequest
import com.costagabe.zamp.property.dto.photo.response.PhotoResponse
import com.costagabe.zamp.property.service.PhotoService
import jakarta.validation.Valid
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.DELETE
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.PUT
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import java.util.UUID

@Path("/buildings/{buildingId}/photos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class PhotoController(private val photoService: PhotoService) {

    @GET
    @HasRole("ADMIN", "EMPLOYEE", "CLIENT")
    fun list(@PathParam("buildingId") buildingId: UUID): List<PhotoResponse> = photoService.list(buildingId)

    @POST
    @HasRole("ADMIN", "EMPLOYEE")
    fun create(@PathParam("buildingId") buildingId: UUID, @Valid request: CreatePhotoRequest): PhotoResponse =
        photoService.create(buildingId, request)

    @DELETE
    @Path("/{id}")
    @HasRole("ADMIN", "EMPLOYEE")
    fun delete(@PathParam("buildingId") buildingId: UUID, @PathParam("id") photoId: UUID) {
        photoService.delete(buildingId, photoId)
    }

    @PUT
    @Path("/{id}/main")
    @HasRole("ADMIN", "EMPLOYEE")
    fun setMain(@PathParam("buildingId") buildingId: UUID, @PathParam("id") photoId: UUID) {
        photoService.setMain(buildingId, photoId)
    }
}
