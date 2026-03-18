package com.costagabe.zamp.auth.config.audit

import jakarta.enterprise.context.ApplicationScoped
import java.util.UUID
import org.jboss.logging.Logger

/**
 * Serviço responsável por gerenciar o contexto de auditoria.
 * Define o usuário atual que será automaticamente preenchido nos campos de auditoria
 * pelo AuditEntityListener.
 */
@ApplicationScoped
class AuditService {

    private val log = Logger.getLogger(AuditService::class.java)

    /**
     * Define o usuário atual no contexto de auditoria.
     * Deve ser chamado no início de cada request autenticado (ex: em um filter).
     * Os campos createdBy, updatedBy e deletedBy serão preenchidos automaticamente
     * pelo AuditEntityListener antes de salvar no banco.
     *
     * @param userId UUID do usuário autenticado
     */
    fun setCurrentUser(userId: UUID) {
        AuditContextHolder.setCurrentUser(userId)
        log.debugf("Usuário de auditoria definido: %s", userId)
    }

    /**
     * Limpa o contexto de auditoria.
     * Deve ser chamado ao final de cada request (ex: em um finally block).
     */
    fun clearAudit() {
        AuditContextHolder.clear()
        log.debugf("Contexto de auditoria limpo")
    }
}

