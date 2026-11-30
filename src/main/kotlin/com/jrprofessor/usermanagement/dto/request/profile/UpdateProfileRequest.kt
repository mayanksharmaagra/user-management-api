package com.jrprofessor.usermanagement.dto.request.profile

import jakarta.validation.constraints.NotBlank
import java.time.LocalDate

data class UpdateProfileRequest(
    val bio: String? = null,
    @field:NotBlank(message = "city is required")
    val city: String? = null,
    @field:NotBlank(message = "phone is required")
    val phone: String? = null,
    @field:NotBlank(message = "DOB is required")
    val dateOfBirth: LocalDate? = null
)
