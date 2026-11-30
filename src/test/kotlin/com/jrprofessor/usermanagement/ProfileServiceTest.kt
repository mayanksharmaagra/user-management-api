package com.jrprofessor.usermanagement

import com.jrprofessor.usermanagement.dto.request.profile.CreateProfileRequest
import com.jrprofessor.usermanagement.dto.request.profile.UpdateProfileRequest
import com.jrprofessor.usermanagement.entity.Profile
import com.jrprofessor.usermanagement.entity.User
import com.jrprofessor.usermanagement.exception.ResourceNotFoundException
import com.jrprofessor.usermanagement.exception.UserNotFoundException
import com.jrprofessor.usermanagement.repository.ProfileRepository
import com.jrprofessor.usermanagement.repository.UserRepository
import com.jrprofessor.usermanagement.service.ProfileService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import java.time.LocalDate
import java.util.Optional

class ProfileServiceTest {

    private lateinit var profileRepository: ProfileRepository
    private lateinit var userRepository: UserRepository
    private lateinit var profileService: ProfileService

    @BeforeEach
    fun setUp() {
        profileRepository = mock(ProfileRepository::class.java)
        userRepository = mock(UserRepository::class.java)
        profileService = ProfileService(profileRepository, userRepository)
    }

    @Test
    fun `test create profile successfully`() {
        val user = User(id = 1L, name = "John", email = "john@example.com", age = 25)
        val request = CreateProfileRequest(
            bio = "Hello",
            city = "New York",
            phone = "1234567890",
            dateOfBirth = LocalDate.of(1996, 1, 1)
        )
        val savedProfile = Profile(id = 10L, user = user, bio = "Hello", city = "New York", phone = "1234567890")

        `when`(userRepository.findById(1L)).thenReturn(Optional.of(user))
        `when`(profileRepository.save(any(Profile::class.java))).thenReturn(savedProfile)

        val result = profileService.CreateProfile(1L, request)

        assertNotNull(result)
        assertEquals(10L, result.id)
        assertEquals("Hello", result.bio)
        assertEquals("New York", result.city)
        assertEquals("1234567890", result.phone)
    }

    @Test
    fun `test update profile successfully`() {
        val user = User(id = 1L, name = "John", email = "john@example.com", age = 25)
        val existingProfile = Profile(id = 10L, user = user, bio = "Old Bio", city = "Old City", phone = "0000000000")
        val request = UpdateProfileRequest(bio = "Updated Bio", city = "New City", phone = "1112223333")

        `when`(userRepository.findById(1L)).thenReturn(Optional.of(user))
        `when`(profileRepository.findByUserId(1L)).thenReturn(Optional.of(existingProfile))
        `when`(profileRepository.save(existingProfile)).thenReturn(existingProfile)

        val result = profileService.updateProfile(1L, request)

        assertNotNull(result)
        assertEquals("Updated Bio", result.bio)
        assertEquals("New City", result.city)
        assertEquals("1112223333", result.phone)
    }

    @Test
    fun `test update profile user not found throws exception`() {
        `when`(userRepository.findById(1L)).thenReturn(Optional.empty())

        val request = UpdateProfileRequest(bio = "Updated Bio")

        assertThrows<UserNotFoundException> {
            profileService.updateProfile(1L, request)
        }
    }

    @Test
    fun `test update profile profile not found throws exception`() {
        val user = User(id = 1L, name = "John", email = "john@example.com", age = 25)
        `when`(userRepository.findById(1L)).thenReturn(Optional.of(user))
        `when`(profileRepository.findByUserId(1L)).thenReturn(Optional.empty())

        val request = UpdateProfileRequest(bio = "Updated Bio")

        assertThrows<ResourceNotFoundException> {
            profileService.updateProfile(1L, request)
        }
    }
}
