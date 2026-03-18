package com.costagabe.zamp.property.dto.address.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@JvmRecord
data class CreateAddressRequest(
    val street: @NotBlank String?,
    val neighbourhood: @NotBlank String?,
    val city: @NotBlank String?,
    val state: @NotBlank @Size(min = 2, max = 2) String?,
    val cep: @NotBlank String?,
    val number: @NotBlank String?,
    val complement: String?,
    val latitude: Double?,
    val longitude: Double?
)
