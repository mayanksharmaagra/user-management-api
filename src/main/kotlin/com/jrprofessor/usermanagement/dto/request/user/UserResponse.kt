package com.jrprofessor.usermanagement.dto.request.user

import com.jrprofessor.usermanagement.dto.request.address.AddressResponse
import com.jrprofessor.usermanagement.dto.request.profile.ProfileResponse
import java.time.LocalDateTime

data class UserResponse(
    val id: Long,
    val name: String,
    val email: String,
    val age: Int?,
    val active: Boolean,
    val profile: ProfileResponse?,
    val addresses: List<AddressResponse>,
    val createdAt: LocalDateTime?,
    val updatedAt: LocalDateTime?
)
