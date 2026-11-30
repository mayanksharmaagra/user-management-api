package com.jrprofessor.usermanagement.service

import com.jrprofessor.usermanagement.dto.request.LogoutRequest
import com.jrprofessor.usermanagement.dto.request.RefreshTokenRequest
import com.jrprofessor.usermanagement.dto.request.login.LoginRequest
import com.jrprofessor.usermanagement.dto.request.login.LoginResponse
import com.jrprofessor.usermanagement.dto.request.user.CreateUserRequest
import com.jrprofessor.usermanagement.dto.request.user.UserResponse
import com.jrprofessor.usermanagement.dto.response.AuthTokenResponse
import com.jrprofessor.usermanagement.dto.response.LogoutResponse
import com.jrprofessor.usermanagement.entity.User
import com.jrprofessor.usermanagement.security.JwtService
import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class AuthService(
    private val userService: UserService,
    private val jwtService: JwtService,
    private val refreshTokenService: RefreshTokenService,
    private val oAuth2AccountService: OAuth2AccountService,
    // New dependency
    private val googleTokenService: GoogleTokenService
) {
    @Transactional
    fun register(request: CreateUserRequest): UserResponse {
        return userService.createUser(request)
    }

    @Transactional
    fun login(request: LoginRequest): LoginResponse {
        val user = userService.validateLogin(request)

        val accessToken = jwtService.generateAccessToken(user)
        val refreshToken = refreshTokenService.createRefreshToken(user)

        return LoginResponse(
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresIn = jwtService.tokenExpiration,
            refreshTokenExpiresIn = refreshTokenService.refreshTokenExpiration,
            user = user.toResponse()
        )
    }

    @Transactional
    fun refresh(request: RefreshTokenRequest): AuthTokenResponse {
        val storedToken = refreshTokenService.validateRefreshToken(request.refreshToken)
            ?: throw ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid or expired refresh token"
            )
        val user = storedToken.user
        val newAccessToken =
            jwtService.generateAccessToken(user)
        val revoked =
            refreshTokenService.revokeRefreshToken(request.refreshToken)

        if (!revoked) {
            throw ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Refresh token is no longer valid"
            )
        }
        val newRefreshToken =
            refreshTokenService.createRefreshToken(user)

        // 6. Return new token pair
        return AuthTokenResponse(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken,
            tokenType = "Bearer",
            expiresIn = jwtService.tokenExpiration / 1000,
            refreshTokenExpiresIn = refreshTokenService.refreshTokenExpiration / 1000
        )
    }

    @Transactional
    fun logout(request: LogoutRequest): LogoutResponse {

        refreshTokenService.revokeRefreshToken(
            request.refreshToken
        )

        return LogoutResponse(
            message = "Logged out successfully"
        )
    }

    @Transactional
    fun googleLogin(oidcUser: OidcUser): AuthTokenResponse {

        val user = oAuth2AccountService
            .findOrCreateGoogleUser(oidcUser)

        return generateGoogleAuthTokens(user)
    }

    @Transactional
    fun googleLogin(idToken: String): AuthTokenResponse {

        // 1. Verify Google ID Token
        val googleUser =
            googleTokenService.verifyGoogleToken(idToken)

        // 2. Find or create application user
        val user = oAuth2AccountService.findOrCreateGoogleUser(
            subject = googleUser.subject,
            email = googleUser.email,
            emailVerified = true,
            name = googleUser.name
        )

        // 3. Generate backend JWT tokens
        return generateGoogleAuthTokens(user)
    }

    private fun generateGoogleAuthTokens(
        user: User
    ): AuthTokenResponse {

        val accessToken =
            jwtService.generateAccessToken(user)

        val refreshToken =
            refreshTokenService.createRefreshToken(user)

        return AuthTokenResponse(
            accessToken = accessToken,
            refreshToken = refreshToken,
            tokenType = "Bearer",
            expiresIn = jwtService.tokenExpiration / 1000,
            refreshTokenExpiresIn =
                refreshTokenService.refreshTokenExpiration / 1000
        )
    }
}