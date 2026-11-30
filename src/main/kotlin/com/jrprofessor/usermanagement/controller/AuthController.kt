package com.jrprofessor.usermanagement.controller

import com.jrprofessor.usermanagement.dto.request.GoogleLoginRequest
import com.jrprofessor.usermanagement.dto.request.LogoutRequest
import com.jrprofessor.usermanagement.dto.request.RefreshTokenRequest
import com.jrprofessor.usermanagement.dto.request.login.LoginRequest
import com.jrprofessor.usermanagement.dto.request.login.LoginResponse
import com.jrprofessor.usermanagement.dto.request.user.CreateUserRequest
import com.jrprofessor.usermanagement.dto.request.user.UserResponse
import com.jrprofessor.usermanagement.dto.response.ApiResponse
import com.jrprofessor.usermanagement.dto.response.AuthTokenResponse
import com.jrprofessor.usermanagement.dto.response.LogoutResponse
import com.jrprofessor.usermanagement.entity.RefreshToken
import com.jrprofessor.usermanagement.repository.RefreshTokenRepository
import com.jrprofessor.usermanagement.security.JwtService
import com.jrprofessor.usermanagement.service.AuthService
import com.jrprofessor.usermanagement.service.RefreshTokenService
import com.jrprofessor.usermanagement.service.UserService
import com.jrprofessor.usermanagement.service.toResponse
import jakarta.validation.Valid
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")

class AuthController(
    private val authService: AuthService,
) {

    @PostMapping("/register")
//    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody request: CreateUserRequest): ResponseEntity<ApiResponse<UserResponse>> {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse(
                    statusCode = HttpStatus.CREATED.value(),
                    message = "User created successfully",
                    success = true,
                    data = authService.register(request)
                )
            )
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<ApiResponse<LoginResponse>> {

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    statusCode = HttpStatus.OK.value(),
                    message = "User Login successfully",
                    success = true,
                    data = authService.login(request)
                )
            )
    }

    @PostMapping("/refresh")
    fun refreshToken(@Valid @RequestBody request: RefreshTokenRequest): ResponseEntity<ApiResponse<AuthTokenResponse>> {
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    statusCode = HttpStatus.OK.value(),
                    success = true,
                    data = authService.refresh(request),
                    message = ""
                )
            )
    }

    @PostMapping("/logout")
    fun logout(
        @Valid @RequestBody request: LogoutRequest
    ): ResponseEntity<LogoutResponse> {

        return ResponseEntity.ok(
            authService.logout(request)
        )
    }

    @PostMapping("/google")
    fun googleLogin(
        @Valid @RequestBody request: GoogleLoginRequest
    ): ResponseEntity<ApiResponse<AuthTokenResponse>> {

        val tokenResponse = authService.googleLogin(
            request.idToken
        )

        val response = ApiResponse(
            statusCode = HttpStatus.OK.value(),
            success = true,
            message = "Google login successful",
            data = tokenResponse
        )

        return ResponseEntity.ok(response)
    }
}