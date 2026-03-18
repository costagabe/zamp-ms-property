package com.costagabe.zamp.property.repository

import com.costagabe.zamp.property.entity.PropertyValuation
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class PropertyValuationRepository : PanacheRepositoryBase<PropertyValuation?, UUID?>

