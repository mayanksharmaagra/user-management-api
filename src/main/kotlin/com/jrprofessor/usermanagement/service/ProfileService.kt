package com.jrprofessor.usermanagement.service

import com.jrprofessor.usermanagement.dto.request.profile.CreateProfileRequest
import com.jrprofessor.usermanagement.dto.request.profile.ProfileResponse
import com.jrprofessor.usermanagement.dto.request.profile.UpdateProfileRequest
import com.jrprofessor.usermanagement.exception.ResourceNotFoundException
import com.jrprofessor.usermanagement.exception.UserNotFoundException
import com.jrprofessor.usermanagement.repository.ProfileRepository
import com.jrprofessor.usermanagement.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProfileService(
    private val profileRepository: ProfileRepository,
    private val userRepository: UserRepository
) {

    @Transactional
    fun CreateProfile(userId: Long, createProfileRequest: CreateProfileRequest): ProfileResponse {
        val user = userRepository
            .findById(userId)
            .orElseThrow {
                UserNotFoundException("User with id $userId not found")
            }
        if (user.profile != null) {
            throw RuntimeException("Profile already exists")
        }
        val profile = createProfileRequest.toProfile(user)
        user.assignProfile(profile)

        val savedProfile = profileRepository.save(profile)
        return savedProfile.toResponse()
    }

    @Transactional
    fun updateProfile(userId: Long, updateProfileRequest: UpdateProfileRequest): ProfileResponse {
       userRepository.findById(userId).orElseThrow {
            UserNotFoundException("User with id $userId not found")
        }

        val profile = profileRepository.findByUserId(userId)
            .orElseThrow {
                ResourceNotFoundException(
                    "Profile not found for user with id $userId"
                )
            }

        updateProfileRequest.bio?.let { profile.bio = it }
        updateProfileRequest.city?.let { profile.city = it }
        updateProfileRequest.phone?.let { profile.phone = it }

        val updatedProfile = profileRepository.save(profile)
        return updatedProfile.toResponse()
    }
}
