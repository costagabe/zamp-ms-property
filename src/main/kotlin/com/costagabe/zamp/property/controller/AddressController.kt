package com.costagabe.zamp.property.controller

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
    fun find(@PathParam("id") id: UUID): AddressResponse = addressService.findById(id)

    @POST
    fun create(@Valid request: CreateAddressRequest): AddressResponse = addressService.create(request)

    @PUT
    @Path("/{id}")
    fun update(@PathParam("id") id: UUID, @Valid request: UpdateAddressRequest): AddressResponse =
        addressService.update(id, request)

    @DELETE
    @Path("/{id}")
    fun delete(@PathParam("id") id: UUID) {
        addressService.delete(id)
    }
}

