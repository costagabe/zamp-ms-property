package com.costagabe.zamp.property.exception

import jakarta.ws.rs.WebApplicationException
import jakarta.ws.rs.core.Response

data class ErrorResponse(val mensagem: String)

class ApiException(message: String, status: Response.Status) : WebApplicationException(
    Response.status(status).entity(ErrorResponse(message)).build()
)

