package com.jrprofessor.usermanagement.exception

import com.jrprofessor.usermanagement.dto.response.ErrorResponse
import com.jrprofessor.usermanagement.dto.response.ApiResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(EmailAlreadyExistException::class)
    fun handleEmailAlreadyExist(ex: EmailAlreadyExistException): ResponseEntity<ApiResponse<Nothing>> {
        val apiResponse = ApiResponse(
            statusCode = HttpStatus.BAD_REQUEST.value(),
            success = false,
            message = ex.message ?: "Email already exists",
            data = null
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse)
    }

    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFound(ex: UserNotFoundException): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            status = HttpStatus.NOT_FOUND.value(),
            message = ex.message ?: "User not found"
        )
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse)
    }

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleResourceNotFound(ex: ResourceNotFoundException): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            status = HttpStatus.NOT_FOUND.value(),
            message = ex.message ?: "Resource not found"
        )
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationException(
        ex: MethodArgumentNotValidException
    ): ResponseEntity<ApiResponse<Map<String, String>>> {

        val errors = ex.bindingResult.fieldErrors.associate {
            it.field to (it.defaultMessage ?: "Invalid value")
        }

        return ResponseEntity
            .badRequest()
            .body(
                ApiResponse(
                    statusCode = 400,
                    message = "Validation failed",
                    data = errors,
                    success = false
                )
            )
    }

    @ExceptionHandler(BadCredentialsException::class)
    fun handleBadCredentials(
        ex: BadCredentialsException
    ): ResponseEntity<ApiResponse<Nothing>> {
        val apiResponse = ApiResponse<Nothing>(
            statusCode = HttpStatus.UNAUTHORIZED.value(),
            success = false,
            message = "Invalid email or password",
            data = null
        )

        return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(apiResponse)
    }
}
