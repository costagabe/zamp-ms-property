package com.costagabe.zamp.property.entity

import com.costagabe.zamp.property.entity.enums.KeyHandoverStatusEnum
import com.costagabe.zamp.property.entity.enums.KeyHandoverTypeEnum
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDate
import java.util.UUID
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.SQLRestriction
import org.hibernate.type.SqlTypes

@Entity
@Table(name = "key_handover")
@SQLDelete(sql = "UPDATE key_handover SET is_deleted = true, last_updated_at = NOW(), deleted_at = NOW() WHERE id = ?")
@SQLRestriction("is_deleted = false")
class KeyHandover(
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "building_id", nullable = false)
    var building: Building? = null,

    @Column(nullable = false)
    var contractId: UUID? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var type: KeyHandoverTypeEnum? = null,

    @Column(nullable = false)
    var inspectionDate: LocalDate? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: KeyHandoverStatusEnum? = null,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    var checklist: MutableMap<String?, Any?>? = mutableMapOf(),

    @Column(columnDefinition = "TEXT")
    var observations: String? = null,

    @ManyToMany
    @JoinTable(
        name = "key_handover_photo",
        joinColumns = [JoinColumn(name = "key_handover_id")],
        inverseJoinColumns = [JoinColumn(name = "photo_id")]
    )
    var photos: MutableSet<Photo?>? = mutableSetOf(),

    var signedByTenant: Boolean? = null,

    var signedByOwner: Boolean? = null
) : BaseEntity() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is KeyHandover) return false
        return id == other.id
    }

    override fun hashCode(): Int = id?.hashCode() ?: 0
}
