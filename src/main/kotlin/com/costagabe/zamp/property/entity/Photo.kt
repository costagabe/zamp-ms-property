package com.costagabe.zamp.property.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.SQLRestriction

@Entity
@Table(name = "photo")
@SQLDelete(sql = "UPDATE photo SET is_deleted = true, last_updated_at = NOW(), deleted_at = NOW() WHERE id = ?")
@SQLRestriction("is_deleted = false")
class Photo(
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "building_id", nullable = false)
    var building: Building? = null,

    @Column(nullable = false)
    var contentType: String? = null,

    @Column(nullable = false)
    var size: Long? = null,

    @Column(nullable = false)
    var publicPath: String? = null,

    @Column(nullable = false)
    var storagePath: String? = null,

    @Column(nullable = false)
    var bucket: String? = null,

    @Column(nullable = false)
    var filename: String? = null,

    @Column(nullable = false)
    var extension: String? = null,

    var orderIndex: Int? = null,

    var main: Boolean? = null
) : BaseEntity() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Photo) return false
        return id == other.id
    }

    override fun hashCode(): Int = id?.hashCode() ?: 0
}
