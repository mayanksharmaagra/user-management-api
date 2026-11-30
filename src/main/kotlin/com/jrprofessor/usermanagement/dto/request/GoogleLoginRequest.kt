package com.jrprofessor.usermanagement.dto.request

import jakarta.validation.constraints.NotBlank

data class GoogleLoginRequest(
    @field:NotBlank(message = "Google ID token is required")
    val idToken: String
)