package com.jrprofessor.usermanagement.dto.request

import com.jrprofessor.usermanagement.entity.RefreshToken
import jakarta.validation.constraints.NotBlank

data class RefreshTokenRequest(
    @field:NotBlank
    val refreshToken: String
)