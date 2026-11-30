package com.jrprofessor.usermanagement.dto.request.profile

import java.time.LocalDate

data class ProfileResponse(
    val id: Long,
    val bio: String?,
    val city: String?,
    val phone: String?,
    val dateOfBirth: LocalDate?
)