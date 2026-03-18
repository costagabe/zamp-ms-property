package com.costagabe.zamp.property.dto.visit.filter

import com.costagabe.zamp.property.entity.enums.VisitStatusEnum
import jakarta.ws.rs.QueryParam
import java.util.UUID

data class VisitFilter(
    @field:QueryParam("filter_building_id")
    val buildingId: UUID? = null,
    
    @field:QueryParam("filter_status")
    val status: VisitStatusEnum? = null
) {
    fun toQuery(): Pair<String, Map<String, Any>> {
        val conditions = mutableListOf<String>()
        val params = mutableMapOf<String, Any>()

        buildingId?.let {
            conditions.add("building.id = :buildingId")
            params["buildingId"] = it
        }

        status?.let {
            conditions.add("status = :status")
            params["status"] = it
        }

        return conditions.joinToString(" and ").ifEmpty { "1 = 1" } to params
    }
}
