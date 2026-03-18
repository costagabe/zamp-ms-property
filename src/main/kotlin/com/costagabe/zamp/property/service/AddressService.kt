package com.costagabe.zamp.property.service

import com.costagabe.zamp.property.dto.address.request.CreateAddressRequest
import com.costagabe.zamp.property.dto.address.request.UpdateAddressRequest
import com.costagabe.zamp.property.dto.address.response.AddressResponse
import com.costagabe.zamp.property.entity.Address
import com.costagabe.zamp.property.exception.ApiException
import com.costagabe.zamp.property.repository.AddressRepository
import jakarta.enterprise.context.ApplicationScoped
import jakarta.transaction.Transactional
import jakarta.ws.rs.core.Response
import java.util.UUID

@ApplicationScoped
class AddressService(private val addressRepository: AddressRepository) {

    fun findById(id: UUID): AddressResponse {
        val entity = addressRepository.findById(id) ?: throw ApiException("Endereço não encontrado", Response.Status.NOT_FOUND)
        return AddressResponse.from(entity)!!
    }

    @Transactional
    fun create(request: CreateAddressRequest): AddressResponse {
        val entity = Address(
            street = request.street,
            neighbourhood = request.neighbourhood,
            city = request.city,
            state = request.state,
            cep = request.cep,
            number = request.number,
            complement = request.complement,
            latitude = request.latitude,
            longitude = request.longitude
        )
        addressRepository.persist(entity)
        return AddressResponse.from(entity)!!
    }

    @Transactional
    fun update(id: UUID, request: UpdateAddressRequest): AddressResponse {
        val entity = addressRepository.findById(id) ?: throw ApiException("Endereço não encontrado", Response.Status.NOT_FOUND)
        request.street?.let { entity.street = it }
        request.neighbourhood?.let { entity.neighbourhood = it }
        request.city?.let { entity.city = it }
        request.state?.let { entity.state = it }
        request.cep?.let { entity.cep = it }
        request.number?.let { entity.number = it }
        request.complement?.let { entity.complement = it }
        request.latitude?.let { entity.latitude = it }
        request.longitude?.let { entity.longitude = it }
        return AddressResponse.from(entity)!!
    }

    @Transactional
    fun delete(id: UUID) {
        val entity = addressRepository.findById(id) ?: throw ApiException("Endereço não encontrado", Response.Status.NOT_FOUND)
        addressRepository.delete(entity)
    }
}

