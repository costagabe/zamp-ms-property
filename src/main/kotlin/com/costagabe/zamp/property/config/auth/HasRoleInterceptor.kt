package com.costagabe.zamp.auth.config.auth

import jakarta.annotation.Priority
import jakarta.inject.Inject
import jakarta.interceptor.AroundInvoke
import jakarta.interceptor.Interceptor
import jakarta.interceptor.InvocationContext
import jakarta.ws.rs.ForbiddenException
import jakarta.ws.rs.core.HttpHeaders
import jakarta.ws.rs.core.Response
import org.jboss.logging.Logger

/**
 * Interceptor que valida as roles do usuário a partir do header "roles".
 * Trabalha em conjunto com a anotação @HasRole.
 */
@HasRole
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
class HasRoleInterceptor {

    private val log = Logger.getLogger(HasRoleInterceptor::class.java)

    @Inject
    private lateinit var httpHeaders: HttpHeaders

    @AroundInvoke
    fun intercept(context: InvocationContext): Any {
        val annotation = findAnnotation(context)
            ?: return context.proceed()

        val requiredRoles = annotation.value.toSet()
        val userRoles = extractUserRoles()

        log.infof(
            "Validação de role para endpoint: %s",
            context.method.name
        )
        log.debugf(
            "Roles requeridas: %s | Roles do usuário: %s",
            requiredRoles, userRoles
        )

        if (userRoles.none { it in requiredRoles }) {
            log.warnf(
                "Acesso negado ao endpoint %s. Roles requeridas: %s | Roles recebidas: %s",
                context.method.name, requiredRoles, userRoles
            )
            throw ForbiddenException(
                Response.status(Response.Status.FORBIDDEN)
                    .entity(
                        mapOf(
                            "status" to 403,
                            "error" to "Proibido",
                            "message" to "Acesso negado: role insuficiente"
                        )
                    )
                    .build()
            )
        }

        log.debugf("Acesso permitido ao endpoint %s para roles: %s", context.method.name, userRoles)
        return context.proceed()
    }

    private fun extractUserRoles(): Set<String> {
        val header = httpHeaders.getHeaderString("roles") ?: return emptySet()
        val roles = header.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toSet()
        log.debugf("Roles extraídas do header: %s", roles)
        return roles
    }

    private fun findAnnotation(context: InvocationContext): HasRole? {
        return context.method.getAnnotation(HasRole::class.java)
            ?: context.target.javaClass.getAnnotation(HasRole::class.java)
    }
}


