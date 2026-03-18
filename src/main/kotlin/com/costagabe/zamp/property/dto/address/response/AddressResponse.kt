package com.costagabe.zamp.property.dto.address.response

import com.costagabe.zamp.property.entity.Address
import java.util.UUID

@JvmRecord
data class AddressResponse(
    val id: UUID?,
    val street: String?,
    val neighbourhood: String?,
    val city: String?,
    val state: String?,
    val cep: String?,
    val number: String?,
    val complement: String?,
    val latitude: Double?,
    val longitude: Double?
) {
    companion object {
        fun from(address: Address?): AddressResponse? {
            if (address == null) {
                return null
            }
            return AddressResponse(
                address.id,
                address.street,
                address.neighbourhood,
                address.city,
                address.state,
                address.cep,
                address.number,
                address.complement,
                address.latitude,
                address.longitude
            )
        }
    }
}
