package com.costagabe.zamp.auth.config.auth

import jakarta.enterprise.util.Nonbinding
import jakarta.interceptor.InterceptorBinding

/**
 * Anotação para proteger endpoints por role.
 * As roles do usuário são extraídas do header "userRoles" (separadas por vírgula).
 *
 * Exemplo de uso:
 * ```
 * @HasRole("ADMIN")
 * fun adminEndpoint() { ... }
 *
 * @HasRole("ADMIN", "MODERATOR")
 * fun adminOrModeratorEndpoint() { ... }
 * ```
 *
 * Se o usuário não possuir nenhuma das roles informadas, retorna 403 Proibido.
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@InterceptorBinding
annotation class HasRole(

    /**
     * Roles permitidas. O usuário precisa ter pelo menos uma delas.
     */
    @get:Nonbinding
    vararg val value: String
)


