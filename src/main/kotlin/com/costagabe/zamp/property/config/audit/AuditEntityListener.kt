package com.costagabe.zamp.auth.config.audit

import com.costagabe.zamp.property.entity.BaseEntity
import jakarta.persistence.PrePersist
import jakarta.persistence.PreRemove
import jakarta.persistence.PreUpdate
import java.time.LocalDateTime
import org.jboss.logging.Logger


class AuditEntityListener {

    private val log = Logger.getLogger(AuditEntityListener::class.java)


    @PrePersist
    fun onPrePersist(entity: BaseEntity) {
        val currentUser = AuditContextHolder.getCurrentUser()
        if (currentUser != null) {
            entity.createdBy = currentUser
            entity.updatedBy = currentUser
            log.debugf("Auditoria PrePersist: createdBy=%s, updatedBy=%s", currentUser, currentUser)
        } else {
            log.debugf("Nenhum usuário no contexto para auditoria PrePersist")
        }
    }


    @PreUpdate
    fun onPreUpdate(entity: BaseEntity) {
        val currentUser = AuditContextHolder.getCurrentUser()
        if (currentUser != null) {
            entity.updatedBy = currentUser
            log.debugf("Auditoria PreUpdate: updatedBy=%s", currentUser)
        } else {
            log.debugf("Nenhum usuário no contexto para auditoria PreUpdate")
        }
    }


    @PreRemove
    fun onPreRemove(entity: BaseEntity) {
        val currentUser = AuditContextHolder.getCurrentUser()
        if (currentUser != null) {
            entity.deletedBy = currentUser
            entity.deleteAt = LocalDateTime.now()
            log.debugf("Auditoria PreRemove: deletedBy=%s", currentUser)
        } else {
            log.debugf("Nenhum usuário no contexto para auditoria PreRemove")
        }
    }
}
