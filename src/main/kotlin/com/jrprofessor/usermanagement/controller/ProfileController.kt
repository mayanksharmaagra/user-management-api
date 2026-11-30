package com.jrprofessor.usermanagement.controller

import com.jrprofessor.usermanagement.dto.request.profile.CreateProfileRequest
import com.jrprofessor.usermanagement.dto.request.profile.ProfileResponse
import com.jrprofessor.usermanagement.dto.request.profile.UpdateProfileRequest
import com.jrprofessor.usermanagement.dto.response.ApiResponse
import com.jrprofessor.usermanagement.service.ProfileService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/users")
class ProfileController(private val profileService: ProfileService) {

    @PostMapping("/{id}/profile")
    fun CreateProfile(
        @PathVariable("id") id: Long,
        @Valid @RequestBody request: CreateProfileRequest
    ): ResponseEntity<ApiResponse<ProfileResponse>> {
        val profile = profileService.CreateProfile(id, request)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse(
                    statusCode = HttpStatus.CREATED.value(),
                    success = true,
                    message = "Profile created successfully",
                    data = profile
                )
            )
    }

    @PutMapping("/{id}/profile")
    fun updateProfile(
        @PathVariable("id") id: Long,
        @Valid @RequestBody request: UpdateProfileRequest
    ): ResponseEntity<ApiResponse<ProfileResponse>> {
        val profile = profileService.updateProfile(id, request)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    statusCode = HttpStatus.OK.value(),
                    success = true,
                    message = "Profile updated successfully",
                    data = profile
                )
            )
    }
}
