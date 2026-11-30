package com.jrprofessor.usermanagement.controller

import com.jrprofessor.usermanagement.dto.request.user.UserResponse
import com.jrprofessor.usermanagement.dto.response.ApiResponse
import com.jrprofessor.usermanagement.service.AdminService
import com.jrprofessor.usermanagement.service.UserService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
class AdminController(private val adminService: AdminService) {

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    fun adminDashboard(): ResponseEntity<ApiResponse<String>>{
        println("ADMIN DASHBOARD METHOD EXECUTED")
        return ResponseEntity.ok(
            ApiResponse(
                statusCode = HttpStatus.OK.value(),
                success = true,
                message = "Admin dashboard accessed successfully",
                data = "Welcome Admin!"
            )
        )
    }

    @GetMapping("/users")
    fun getAllUsers(): ResponseEntity<ApiResponse<List<UserResponse>>> {

        val users = adminService.getAllUsers()

        return ResponseEntity.ok(
            ApiResponse(
                statusCode = HttpStatus.OK.value(),
                success = true,
                message = "Users fetched successfully",
                data = users
            )
        )
    }

    @DeleteMapping("/users/{id}")
    fun deleteUser(
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<Nothing>> {

        adminService.deleteUser(id)

        return ResponseEntity.ok(
            ApiResponse(
                statusCode = HttpStatus.OK.value(),
                success = true,
                message = "User deleted successfully",
                data = null
            )
        )
    }
}