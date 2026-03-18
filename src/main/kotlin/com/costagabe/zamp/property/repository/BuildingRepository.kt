package com.costagabe.zamp.property.repository

import com.costagabe.zamp.property.entity.Building
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import io.quarkus.panache.common.Page
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class BuildingRepository : PanacheRepositoryBase<Building, UUID> {
    fun listPaged(page: Page, query: String, params: Map<String, Any>) =
        find(query, params).page(page)
}
