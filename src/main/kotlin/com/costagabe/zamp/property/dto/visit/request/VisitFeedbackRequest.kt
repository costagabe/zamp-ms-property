package com.costagabe.zamp.property.dto.visit.request

@JvmRecord
data class VisitFeedbackRequest(
    val feedback: String?,
    val rating: Int?
)

