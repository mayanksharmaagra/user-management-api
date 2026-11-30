package com.jrprofessor.usermanagement.service

import com.jrprofessor.usermanagement.dto.request.address.AddressResponse
import com.jrprofessor.usermanagement.dto.request.profile.CreateProfileRequest
import com.jrprofessor.usermanagement.dto.request.profile.ProfileResponse
import com.jrprofessor.usermanagement.dto.request.user.CreateUserRequest
import com.jrprofessor.usermanagement.dto.request.user.UserResponse
import com.jrprofessor.usermanagement.entity.Address
import com.jrprofessor.usermanagement.entity.Profile
import com.jrprofessor.usermanagement.entity.User

fun CreateUserRequest.toUser() = User(
    name = this.name,
    email = this.email,
    age = this.age,
//    passwordHash = this.password
)

fun User.toResponse() = UserResponse(
    id = requireNotNull(id),
    name = name,
    email = email,
    age = age,
    active = active,
    profile = profile?.let {
        it.toResponse()
    },
    addresses = addresses.map {
        it.toResponse()
    },
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun CreateProfileRequest.toProfile(user: User) = Profile(
    user = user,
    bio = this.bio,
    city = this.city,
    phone = this.phone,
    dateOfBirth = this.dateOfBirth

)

fun Profile.toResponse() = ProfileResponse(
    id = this.id!!,
    bio = this.bio,
    city = this.city,
    phone = this.phone,
    dateOfBirth = this.dateOfBirth
)

fun Address.toResponse() = AddressResponse(
    id = this.id!!,
    addressLine = this.addressLine,
    city = this.city,
    state = this.state,
    postalCode = this.postalCode,
    addressType = this.addressType,
    country = this.country
)