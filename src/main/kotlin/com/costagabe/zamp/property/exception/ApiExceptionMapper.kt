package com.costagabe.zamp.property.exception

import jakarta.ws.rs.WebApplicationException
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider

@Provider
class ApiExceptionMapper : ExceptionMapper<Exception> {
    override fun toResponse(exception: Exception): Response {
        return when (exception) {
            is WebApplicationException -> {
                val status = exception.response?.status ?: Response.Status.INTERNAL_SERVER_ERROR.statusCode
                Response.status(status)
                    .entity(exception.response?.entity ?: ErrorResponse(exception.message ?: "Erro de aplicação"))
                    .build()
            }

            else -> Response.serverError()
                .entity(ErrorResponse(exception.message ?: "Erro inesperado"))
                .build()
        }
    }
}

