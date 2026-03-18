package com.costagabe.zamp.property.dto.building.request

import com.costagabe.zamp.property.dto.address.request.CreateAddressRequest
import com.costagabe.zamp.property.dto.photo.request.CreatePhotoRequest
import com.costagabe.zamp.property.entity.enums.BuildingStatusEnum
import com.costagabe.zamp.property.entity.enums.PropertyTypeEnum
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@JvmRecord
data class CreateBuildingRequest(
    val companyId: @NotNull UUID?,
    val ownerId: @NotNull UUID?,
    val capitationDate: LocalDate?,
    val address: @Valid @NotNull CreateAddressRequest?,
    val status: @NotNull BuildingStatusEnum?,
    val propertyType: @NotNull PropertyTypeEnum?,
    val area: BigDecimal?,
    val bedrooms: Int?,
    val bathrooms: Int?,
    val parkingSpaces: Int?,
    val description: String?,
    val rentValue: BigDecimal?,
    val saleValue: BigDecimal?,
    val condominiumFee: BigDecimal?,
    val iptuValue: BigDecimal?,
    val photos: MutableSet<CreatePhotoRequest?>?
)
