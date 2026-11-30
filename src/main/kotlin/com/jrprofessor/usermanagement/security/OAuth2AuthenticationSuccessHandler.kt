package com.jrprofessor.usermanagement.security

import com.jrprofessor.usermanagement.dto.response.ApiResponse
import com.jrprofessor.usermanagement.service.AuthService
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.oauth2.core.oidc.user.OidcUser
@Component
class OAuth2AuthenticationSuccessHandler(
    private val authService: AuthService,
    private val objectMapper: ObjectMapper
) : AuthenticationSuccessHandler {

    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication
    ) {
        val oidcUser = authentication.principal as OidcUser

        val tokenResponse = authService.googleLogin(oidcUser)

        val body = ApiResponse(
            statusCode = HttpStatus.OK.value(),
            success = true,
            message = "Google login successful",
            data = tokenResponse
        )

        response.status = HttpStatus.OK.value()
        response.contentType = MediaType.APPLICATION_JSON_VALUE

        response.writer.write(
            objectMapper.writeValueAsString(body)
        )
    }
}