package com.jrprofessor.usermanagement.dto.response

data class ApiResponse<T> (
    val statusCode: Int,
    val success: Boolean,
    val message: String,
    val data: T?
)