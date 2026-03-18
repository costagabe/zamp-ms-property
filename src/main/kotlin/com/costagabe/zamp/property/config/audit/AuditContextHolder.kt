package com.costagabe.zamp.auth.config.audit

import java.util.UUID

/**
 * Holder para armazenar o usuário atual em ThreadLocal.
 * Permite que o AuditEntityListener acesse o usuário autenticado sem CDI.
 */
object AuditContextHolder {
    private val userThreadLocal: ThreadLocal<UUID?> = ThreadLocal()

    fun setCurrentUser(userId: UUID?) {
        userThreadLocal.set(userId)
    }

    fun getCurrentUser(): UUID? = userThreadLocal.get()

    fun clear() {
        userThreadLocal.remove()
    }
}

