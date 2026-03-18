package com.costagabe.zamp.property.entity

import com.costagabe.zamp.property.entity.enums.BuildingStatusEnum
import com.costagabe.zamp.property.entity.enums.PropertyTypeEnum
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToMany
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.SQLRestriction

@Entity
@Table(name = "building")
@SQLDelete(sql = "UPDATE building SET is_deleted = true, last_updated_at = NOW(), deleted_at = NOW() WHERE id = ?")
@SQLRestriction("is_deleted = false")
class Building(
    @Column(nullable = false)
    var companyId: UUID? = null,

    @Column(nullable = false)
    var ownerId: UUID? = null,

    var capitationDate: LocalDate? = null,

    @OneToOne(fetch = FetchType.LAZY, cascade = [CascadeType.ALL], optional = false)
    @JoinColumn(name = "address_id", nullable = false)
    var address: Address? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: BuildingStatusEnum? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var propertyType: PropertyTypeEnum? = null,

    var area: BigDecimal? = null,

    var bedrooms: Int? = null,

    var bathrooms: Int? = null,

    var parkingSpaces: Int? = null,

    @Column(columnDefinition = "TEXT")
    var description: String? = null,

    var rentValue: BigDecimal? = null,

    var saleValue: BigDecimal? = null,

    var condominiumFee: BigDecimal? = null,

    var iptuValue: BigDecimal? = null,

    @OneToMany(mappedBy = "building", cascade = [CascadeType.ALL], orphanRemoval = true)
    var photos: MutableSet<Photo?>? = mutableSetOf()
) : BaseEntity() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Building) return false
        return id == other.id
    }

    override fun hashCode(): Int = id?.hashCode() ?: 0
}
