package com.costagabe.zamp.property.entity

import jakarta.persistence.Column
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import java.time.LocalDateTime
import java.util.UUID
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.UuidGenerator

@MappedSuperclass
@SQLRestriction("is_deleted is false")
abstract class BaseEntity(
    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    var id: UUID = UUID(0, 0),

    @Column(name = "created_by")
    var createdBy: UUID? = null,

    @Column(name = "updated_by")
    var updatedBy: UUID? = null,

    @Column(name = "deleted_by")
    var deletedBy: UUID? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null,

    @Column(name = "last_updated_at")
    var lastUpdatedAt: LocalDateTime? = null,

    @jakarta.persistence.Version
    @Column(name = "version", nullable = false)
    var version: Int = 1,

    @Column(name = "is_deleted", nullable = false)
    var isDeleted: Boolean = false,

    @Column(name = "deleted_at")
    var deleteAt: LocalDateTime? = null
) {
    @jakarta.persistence.PrePersist
    fun onPrePersist() {
        createdAt = LocalDateTime.now()
        lastUpdatedAt = LocalDateTime.now()
    }

    @jakarta.persistence.PreUpdate
    fun onPreUpdate() {
        lastUpdatedAt = LocalDateTime.now()
    }
}
