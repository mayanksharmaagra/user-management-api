package com.jrprofessor.usermanagement.dto.response

data class VerifiedGoogleUser(
    val subject: String,
    val email: String,
    val name: String?
)