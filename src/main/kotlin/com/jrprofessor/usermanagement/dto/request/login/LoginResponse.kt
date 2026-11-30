package com.jrprofessor.usermanagement.dto.request.login

import com.jrprofessor.usermanagement.dto.request.user.UserResponse

data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresIn: Long,
    val refreshTokenExpiresIn: Long,
    val user: UserResponse
)