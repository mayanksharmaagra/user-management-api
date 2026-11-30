package com.jrprofessor.usermanagement.dto.request.profile

import jakarta.validation.constraints.Pattern
import java.time.LocalDate


data class CreateProfileRequest (
    val bio: String,
    val city: String,
    @field:Pattern(
        regexp = "^[6-9][0-9]{9}$",
        message = "Phone number must be a valid 10-digit Indian mobile number"
    )
    val phone: String?,
    val dateOfBirth: LocalDate
)