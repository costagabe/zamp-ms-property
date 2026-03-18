package com.costagabe.zamp.property.dto.building.filter

import com.costagabe.zamp.property.entity.enums.PropertyTypeEnum
import jakarta.ws.rs.QueryParam
import java.math.BigDecimal

data class BuildingFilter(
    @field:QueryParam("filter_city")
    val city: String? = null,
    
    @field:QueryParam("filter_neighbourhood")
    val neighbourhood: String? = null,
    
    @field:QueryParam("filter_type")
    val type: PropertyTypeEnum? = null,
    
    @field:QueryParam("filter_min_value")
    val minPrice: BigDecimal? = null,
    
    @field:QueryParam("filter_max_value")
    val maxPrice: BigDecimal? = null,
    
    @field:QueryParam("filter_min_area")
    val minArea: BigDecimal? = null,
    
    @field:QueryParam("filter_bedrooms")
    val rooms: Int? = null
) {
    fun toQuery(): Pair<String, Map<String, Any>> {
        val conditions = mutableListOf<String>()
        val params = mutableMapOf<String, Any>()

        city?.takeIf { it.isNotBlank() }?.let {
            conditions.add("lower(address.city) like :city")
            params["city"] = "%${it.lowercase()}%"
        }

        neighbourhood?.takeIf { it.isNotBlank() }?.let {
            conditions.add("lower(address.neighbourhood) like :neighbourhood")
            params["neighbourhood"] = "%${it.lowercase()}%"
        }

        type?.let {
            conditions.add("propertyType = :type")
            params["type"] = it
        }

        minPrice?.let {
            conditions.add("(rentValue >= :minPrice or saleValue >= :minPrice)")
            params["minPrice"] = it
        }

        maxPrice?.let {
            conditions.add("(rentValue <= :maxPrice or saleValue <= :maxPrice)")
            params["maxPrice"] = it
        }

        minArea?.let {
            conditions.add("area >= :minArea")
            params["minArea"] = it
        }

        rooms?.let {
            conditions.add("bedrooms >= :rooms")
            params["rooms"] = it
        }

        return conditions.joinToString(" and ").ifEmpty { "1 = 1" } to params
    }
}
