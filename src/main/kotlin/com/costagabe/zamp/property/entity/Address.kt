package com.costagabe.zamp.property.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.SQLRestriction

@Entity
@Table(name = "address")
@SQLDelete(sql = "UPDATE address SET is_deleted = true, last_updated_at = NOW(), deleted_at = NOW() WHERE id = ?")
@SQLRestriction("is_deleted = false")
class Address(
    @Column(nullable = false)
    var street: String? = null,

    @Column(nullable = false)
    var neighbourhood: String? = null,

    @Column(nullable = false)
    var city: String? = null,

    @Column(nullable = false, length = 2)
    var state: String? = null,

    @Column(nullable = false)
    var cep: String? = null,

    @Column(nullable = false)
    var number: String? = null,

    var complement: String? = null,

    var latitude: Double? = null,

    var longitude: Double? = null
) : BaseEntity() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Address) return false
        return id == other.id
    }

    override fun hashCode(): Int = id?.hashCode() ?: 0
}
