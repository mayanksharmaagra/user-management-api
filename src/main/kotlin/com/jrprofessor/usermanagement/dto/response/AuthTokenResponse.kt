package com.jrprofessor.usermanagement.dto.response

data class AuthTokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: Long,
    val refreshTokenExpiresIn: Long
)