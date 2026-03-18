package com.costagabe.zamp.property.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.SQLRestriction

@Entity
@Table(name = "property_valuation")
@SQLDelete(sql = "UPDATE property_valuation SET is_deleted = true, last_updated_at = NOW(), deleted_at = NOW() WHERE id = ?")
@SQLRestriction("is_deleted = false")
class PropertyValuation(
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "building_id", nullable = false)
    var building: Building? = null,

    @Column(nullable = false)
    var evaluatorName: String? = null,

    @Column(nullable = false)
    var evaluationDate: LocalDate? = null,

    @Column(nullable = false)
    var estimatedValue: BigDecimal? = null,

    var methodology: String? = null,

    @Column(columnDefinition = "TEXT")
    var notes: String? = null
) : BaseEntity() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PropertyValuation) return false
        return id == other.id
    }

    override fun hashCode(): Int = id?.hashCode() ?: 0
}
