package com.costagabe.zamp.property.dto.building.response

import com.costagabe.zamp.property.dto.address.response.AddressResponse
import com.costagabe.zamp.property.dto.photo.response.PhotoResponse
import com.costagabe.zamp.property.entity.Building
import com.costagabe.zamp.property.entity.Photo
import com.costagabe.zamp.property.entity.enums.BuildingStatusEnum
import com.costagabe.zamp.property.entity.enums.PropertyTypeEnum
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
import java.util.stream.Collectors

@JvmRecord
data class BuildingResponse(
    val id: UUID?,
    val companyId: UUID?,
    val ownerId: UUID?,
    val capitationDate: LocalDate?,
    val address: AddressResponse?,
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
    val photos: MutableSet<PhotoResponse?>?
) {
    companion object {
        fun from(building: Building?): BuildingResponse? {
            if (building == null) {
                return null
            }
            val fotos: MutableSet<PhotoResponse?> = building.photos?.map { PhotoResponse.from(it) }?.toMutableSet()
                ?: mutableSetOf()

            return BuildingResponse(
                building.id,
                building.companyId,
                building.ownerId,
                building.capitationDate,
                AddressResponse.from(building.address),
                building.status,
                building.propertyType,
                building.area,
                building.bedrooms,
                building.bathrooms,
                building.parkingSpaces,
                building.description,
                building.rentValue,
                building.saleValue,
                building.condominiumFee,
                building.iptuValue,
                fotos
            )
        }
    }
}
