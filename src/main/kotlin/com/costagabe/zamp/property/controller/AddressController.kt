package com.costagabe.zamp.property.controller

import com.costagabe.zamp.auth.config.auth.HasRole
import com.costagabe.zamp.property.dto.address.request.CreateAddressRequest
import com.costagabe.zamp.property.dto.address.request.UpdateAddressRequest
import com.costagabe.zamp.property.dto.address.response.AddressResponse
import com.costagabe.zamp.property.service.AddressService
import jakarta.validation.Valid
import jakarta.ws.rs.*
import jakarta.ws.rs.core.MediaType
import java.util.UUID

@Path("/addresses")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class AddressController(private val addressService: AddressService) {

    @GET
    @Path("/{id}")
    @HasRole("ADMIN", "EMPLOYEE")
    fun find(@PathParam("id") id: UUID): AddressResponse = addressService.findById(id)

    @POST
    @HasRole("ADMIN", "EMPLOYEE")
    fun create(@Valid request: CreateAddressRequest): AddressResponse = addressService.create(request)

    @PUT
    @Path("/{id}")
    @HasRole("ADMIN", "EMPLOYEE")
    fun update(@PathParam("id") id: UUID, @Valid request: UpdateAddressRequest): AddressResponse =
        addressService.update(id, request)

    @DELETE
    @Path("/{id}")
    @HasRole("ADMIN")
    fun delete(@PathParam("id") id: UUID) {
        addressService.delete(id)
    }
}
