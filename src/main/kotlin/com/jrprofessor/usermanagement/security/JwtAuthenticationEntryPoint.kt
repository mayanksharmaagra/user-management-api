package com.jrprofessor.usermanagement.security

import com.jrprofessor.usermanagement.dto.response.ApiResponse
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper

@Component
class JwtAuthenticationEntryPoint(
    private val objectMapper: ObjectMapper
) : AuthenticationEntryPoint {
    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException
    ) {
        println("ENTRY POINT CALLED")
        println("AUTH EXCEPTION: ${authException.javaClass.name}")
        response.status = HttpStatus.UNAUTHORIZED.value()
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        val body = ApiResponse<Nothing>(
            statusCode = HttpStatus.UNAUTHORIZED.value(),
            success = false,
            message = "Authentication required. Please provide a valid access token.",
            data = null
        )
        response.writer.write(objectMapper.writeValueAsString(body))
    }

}