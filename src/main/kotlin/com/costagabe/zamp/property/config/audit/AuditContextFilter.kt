package com.costagabe.zamp.auth.config.audit

import jakarta.enterprise.context.ApplicationScoped
import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerRequestFilter
import jakarta.ws.rs.container.ContainerResponseContext
import jakarta.ws.rs.container.ContainerResponseFilter
import jakarta.ws.rs.ext.Provider
import java.util.UUID
import org.jboss.logging.Logger


@Provider
@ApplicationScoped
class AuditContextFilter(
    private val auditService: AuditService
) : ContainerRequestFilter, ContainerResponseFilter {

    private val log = Logger.getLogger(AuditContextFilter::class.java)

    override fun filter(requestContext: ContainerRequestContext) {
        val userIdHeader = requestContext.getHeaderString("supabaseUserId")

        if (!userIdHeader.isNullOrBlank()) {
            try {
                val userId = UUID.fromString(userIdHeader)
                auditService.setCurrentUser(userId)
                log.debugf("Contexto de auditoria preenchido com userId: %s", userId)
            } catch (e: IllegalArgumentException) {
                log.warnf("Header X-User-Id inválido: %s", userIdHeader)
            }
        } else {
            log.debugf("Header X-User-Id não fornecido, auditoria funcionará sem usuário")
        }
    }

    override fun filter(requestContext: ContainerRequestContext, responseContext: ContainerResponseContext) {
        auditService.clearAudit()
        log.debugf("Contexto de auditoria limpo")
    }
}




