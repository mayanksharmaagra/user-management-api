package com.jrprofessor.usermanagement.dto.request.address

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UpdateAddressRequest(

    @field:NotBlank(message = "Address line is required")
    val addressLine: String,

    @field:NotBlank(message = "City is required")
    val city: String,

    @field:NotBlank(message = "State is required")
    val state: String,

    @field:NotBlank(message = "Country is required")
    val country: String,

    @field:NotBlank(message = "Postal code is required")
    @field:Size(max = 20, message = "Postal code cannot exceed 20 characters")
    val postalCode: String,

    @field:NotBlank(message = "Address type is required")
    val addressType: String
)