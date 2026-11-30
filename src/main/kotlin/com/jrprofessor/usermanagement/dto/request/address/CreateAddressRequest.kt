package com.jrprofessor.usermanagement.dto.request.address

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class CreateAddressRequest(

    @field:NotBlank(message = "Address type is required")
    val addressType: String,

    @field:NotBlank(message = "Address line is required")
    @field:Size(max = 255, message = "Address line must not exceed 255 characters")
    val addressLine: String,

    @field:NotBlank(message = "City is required")
    @field:Size(max = 100)
    val city: String,

    @field:NotBlank(message = "State is required")
    @field:Size(max = 100)
    val state: String,

    @field:NotBlank(message = "Country is required")
    @field:Size(max = 100)
    val country: String,

    @field:NotBlank(message = "Pincode is required")
    @field:Pattern(
        regexp = "^[0-9]{6}$",
        message = "Pincode must be exactly 6 digits"
    )
    val postalCode: String
)