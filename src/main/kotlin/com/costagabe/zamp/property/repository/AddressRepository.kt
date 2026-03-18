package com.costagabe.zamp.property.repository

import com.costagabe.zamp.property.entity.Address
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID

@ApplicationScoped
class AddressRepository : PanacheRepositoryBase<Address, UUID>
