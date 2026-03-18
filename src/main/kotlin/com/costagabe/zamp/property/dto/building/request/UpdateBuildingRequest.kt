package com.costagabe.zamp.property.dto.building.request

import com.costagabe.zamp.property.dto.address.request.UpdateAddressRequest
import com.costagabe.zamp.property.dto.photo.request.UpdatePhotoRequest
import com.costagabe.zamp.property.entity.enums.BuildingStatusEnum
import com.costagabe.zamp.property.entity.enums.PropertyTypeEnum
import jakarta.validation.Valid
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@JvmRecord
data class UpdateBuildingRequest(
    val companyId: UUID?,
    val ownerId: UUID?,
    val capitationDate: LocalDate?,
    val address: @Valid UpdateAddressRequest?,
    val status: BuildingStatusEnum?,
    val propertyType: PropertyTypeEnum?,
    val area: BigDecimal?,
    val bedrooms: Int?,
    val bathrooms: Int?,
    val parkingSpaces: Int?,
    val description: String?,
    val rentValue: BigDecimal?,
    val saleValue: BigDecimal?,
    val condominiumFee: BigDecimal?,
    val iptuValue: BigDecimal?,
    val photos: MutableSet<UpdatePhotoRequest?>?
)
