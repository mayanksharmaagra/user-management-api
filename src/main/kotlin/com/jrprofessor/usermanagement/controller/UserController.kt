package com.jrprofessor.usermanagement.controller

import com.jrprofessor.usermanagement.dto.request.address.AddressResponse
import com.jrprofessor.usermanagement.dto.request.address.CreateAddressRequest
import com.jrprofessor.usermanagement.dto.request.user.CreateUserRequest
import com.jrprofessor.usermanagement.dto.request.user.UpdateUserRequest
import com.jrprofessor.usermanagement.dto.request.user.UserResponse
import com.jrprofessor.usermanagement.dto.response.ApiResponse
import com.jrprofessor.usermanagement.entity.User
import com.jrprofessor.usermanagement.service.AddressService
import com.jrprofessor.usermanagement.service.UserService
import jakarta.validation.Valid
import org.springframework.data.jpa.repository.Query
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/users")
class UserController(private val userService: UserService,private val addressService: AddressService) {

    @PostMapping
    fun createUser(@Valid @RequestBody request: CreateUserRequest): ResponseEntity<ApiResponse<UserResponse>> {
        val user = userService.createUser(request)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse(
                    statusCode = HttpStatus.CREATED.value(),
                    message = "User created successfully",
                    success = true,
                    data = user
                )
            )
    }

    @GetMapping("/{id}")
    fun getUserById(@PathVariable("id") id: Long): ResponseEntity<ApiResponse<UserResponse>> {
        val user = userService.getUserDetails(id)
        return ResponseEntity.status(HttpStatus.OK).body(
            ApiResponse(
                statusCode = HttpStatus.OK.value(),
                message = "User fetched successfully",
                success = true,
                data = user
            )
        )
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('USER')")
    fun userDashboard(): ResponseEntity<ApiResponse<String>> {

        return ResponseEntity.ok(
            ApiResponse(
                statusCode = HttpStatus.OK.value(),
                success = true,
                message = "User dashboard accessed successfully",
                data = "Welcome User!"
            )
        )
    }

    @GetMapping("/me")
    fun getMyProfile(
        authentication: Authentication
    ): ResponseEntity<ApiResponse<UserResponse>> {

        val user = authentication.principal as User

        val response = userService.getUserDetails(user.id!!)//30220268329

        return ResponseEntity.ok(
            ApiResponse(
                statusCode = HttpStatus.OK.value(),
                success = true,
                message = "User profile fetched successfully",
                data = response
            )
        )
    }

    @PutMapping("/{id}/profile")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    fun updateUser(
        @PathVariable id: Long,
        @RequestBody request: UpdateUserRequest,
        authentication: Authentication
    ): ResponseEntity<ApiResponse<UserResponse>> {

        val currentUser = authentication.principal as User

        val response = userService.updateUser(
            id,
            request,
            currentUser
        )

        return ResponseEntity.ok().body(
            ApiResponse(
                statusCode = HttpStatus.OK.value(),
                success = true,
                message = "User profile updated successfully",
                data = response
            )
        )
    }

    @GetMapping("/search")
    fun searchUser(
        @RequestParam(required = false) age: Int?,
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) active: Boolean?,
        @RequestParam(required = false) email: String?
    ): ResponseEntity<ApiResponse<List<UserResponse>>> {
        val users = userService.searchUsers(
            age = age,
            name = name,
            active = active,
            email = email
        )
        return ResponseEntity.ok().body(
            ApiResponse(
                statusCode = HttpStatus.OK.value(),
                success = true,
                message = "User search successfully",
                data = users
            )
        )
    }

    @PostMapping("/{id}/addresses")
    fun addAddress(
        @PathVariable("id") id: Long,
        @RequestBody request: CreateAddressRequest
    ): ResponseEntity<ApiResponse<AddressResponse>> {
        val address = addressService.addAddress(id, request)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse(
                    statusCode = HttpStatus.CREATED.value(),
                    success = true,
                    message = "Address created successfully",
                    data = address
                )
            )

    }

    @GetMapping("/{userId}/addresses")
    fun getAddress(
        @PathVariable userId: Long,
    ): ResponseEntity<ApiResponse<List<AddressResponse>>> {
        val address = addressService.getUserAddresses(userId)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    statusCode = HttpStatus.OK.value(),
                    success = true,
                    message = "User addresses fetched successfully",
                    data = address
                )
            )
    }
}
