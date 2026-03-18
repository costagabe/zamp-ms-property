package com.costagabe.zamp.property.repository

import com.costagabe.zamp.property.entity.Visit
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class VisitRepository : PanacheRepositoryBase<Visit?, UUID?>
