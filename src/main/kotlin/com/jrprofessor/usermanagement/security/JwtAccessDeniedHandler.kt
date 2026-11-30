package com.jrprofessor.usermanagement.security

import com.jrprofessor.usermanagement.dto.response.ApiResponse
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper

@Component
class JwtAccessDeniedHandler(private val objectMapper: ObjectMapper): AccessDeniedHandler {
    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException
    ) {
        println("ACCESS DENIED HANDLER CALLED")
        println("ACCESS DENIED EXCEPTION: ${accessDeniedException.javaClass.name}")

        response.status= HttpStatus.FORBIDDEN.value()
        response.contentType= MediaType.APPLICATION_JSON_VALUE

        val body = ApiResponse<Nothing>(
            statusCode = HttpStatus.FORBIDDEN.value(),
            success = false,
            message = "You don't have permission to access this resource.",
            data = null
        )

        response.writer.write(objectMapper.writeValueAsString(body))
    }


}