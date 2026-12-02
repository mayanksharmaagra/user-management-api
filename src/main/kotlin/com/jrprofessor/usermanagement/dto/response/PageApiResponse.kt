package com.jrprofessor.usermanagement.dto.response

import java.time.Instant

data class PageApiResponse<T>(
    val statusCode: Int,
    val success: Boolean = true,
    val message: String,
    val data: List<T>,
    val meta: PageMeta,
    val timestamp: Instant = Instant.now()
)