package com.jrprofessor.usermanagement

import com.jrprofessor.usermanagement.controller.ProfileController
import com.jrprofessor.usermanagement.dto.request.profile.CreateProfileRequest
import com.jrprofessor.usermanagement.dto.request.profile.ProfileResponse
import com.jrprofessor.usermanagement.dto.request.profile.UpdateProfileRequest
import com.jrprofessor.usermanagement.service.ProfileService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.springframework.http.HttpStatus
import java.time.LocalDate

class ProfileControllerTest {

    private lateinit var profileService: ProfileService
    private lateinit var profileController: ProfileController

    @BeforeEach
    fun setUp() {
        profileService = mock(ProfileService::class.java)
        profileController = ProfileController(profileService)
    }

    @Test
    fun `test create profile endpoint`() {
        val request = CreateProfileRequest(
            "Bio",
            "City",
            "123",
            dateOfBirth = LocalDate.of(1996, 1, 1)
        )
        val response = ProfileResponse(
            1L,
            "Bio",
            "City",
            "123",
            dateOfBirth = LocalDate.of(1996, 1, 1)
        )

        `when`(profileService.CreateProfile(1L, request)).thenReturn(response)

        val result = profileController.CreateProfile(1L, request)

        assertEquals(HttpStatus.CREATED, result.statusCode)
        assertEquals(true, result.body?.success)
        assertEquals("Profile created successfully", result.body?.message)
        assertEquals(response, result.body?.data)
    }

    @Test
    fun `test update profile endpoint`() {
        val request = UpdateProfileRequest("Updated Bio", "Updated City", "987")
        val response = ProfileResponse(
            1L,
            "Updated Bio",
            "Updated City",
            "987",
            dateOfBirth = LocalDate.of(1996, 1, 1)
        )

        `when`(profileService.updateProfile(1L, request)).thenReturn(response)

        val result = profileController.updateProfile(1L, request)

        assertEquals(HttpStatus.OK, result.statusCode)
        assertEquals(true, result.body?.success)
        assertEquals("Profile updated successfully", result.body?.message)
        assertEquals(response, result.body?.data)
    }
}
