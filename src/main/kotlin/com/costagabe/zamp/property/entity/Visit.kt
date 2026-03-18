package com.costagabe.zamp.property.entity

import com.costagabe.zamp.property.entity.enums.VisitStatusEnum
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDateTime
import java.util.UUID
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.SQLRestriction

@Entity
@Table(name = "visit")
@SQLDelete(sql = "UPDATE visit SET is_deleted = true, last_updated_at = NOW(), deleted_at = NOW() WHERE id = ?")
@SQLRestriction("is_deleted = false")
class Visit(
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "building_id", nullable = false)
    var building: Building? = null,

    @Column(nullable = false)
    var clientId: UUID? = null,

    @Column(nullable = false)
    var brokerId: UUID? = null,

    @Column(nullable = false)
    var scheduledAt: LocalDateTime? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: VisitStatusEnum? = null,

    @Column(columnDefinition = "TEXT")
    var notes: String? = null,

    @Column(columnDefinition = "TEXT")
    var feedback: String? = null,

    var rating: Int? = null
) : BaseEntity() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Visit) return false
        return id == other.id
    }

    override fun hashCode(): Int = id?.hashCode() ?: 0
}
