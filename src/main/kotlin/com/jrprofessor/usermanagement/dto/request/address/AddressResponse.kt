package com.jrprofessor.usermanagement.dto.request.address

data class AddressResponse(
    val id: Long,
    val addressLine: String,
    val city: String,
    val state: String?,
    val postalCode: String?,
    val country: String,
    val addressType: String
)