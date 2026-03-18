package com.costagabe.zamp.property.dto.address.request

@JvmRecord
data class UpdateAddressRequest(
    val street: String?,
    val neighbourhood: String?,
    val city: String?,
    val state: String?,
    val cep: String?,
    val number: String?,
    val complement: String?,
    val latitude: Double?,
    val longitude: Double?
)
