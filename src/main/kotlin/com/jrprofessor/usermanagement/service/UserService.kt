package com.jrprofessor.usermanagement.service

import com.jrprofessor.usermanagement.config.UserSpecification
import com.jrprofessor.usermanagement.dto.request.login.LoginRequest
import com.jrprofessor.usermanagement.dto.request.user.CreateUserRequest
import com.jrprofessor.usermanagement.dto.request.user.UpdateUserRequest
import com.jrprofessor.usermanagement.dto.request.user.UserResponse
import com.jrprofessor.usermanagement.entity.User
import com.jrprofessor.usermanagement.enums.UserRole
import com.jrprofessor.usermanagement.exception.EmailAlreadyExistException
import com.jrprofessor.usermanagement.exception.ResourceNotFoundException
import com.jrprofessor.usermanagement.exception.UserNotFoundException
import com.jrprofessor.usermanagement.repository.UserRepository
import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.data.jpa.domain.Specification
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
) {
    val logger = LoggerFactory.getLogger(UserService::class.java)

    @Transactional
    fun createUser(request: CreateUserRequest): UserResponse {

        if (userRepository.findByEmail(request.email).isPresent) {
            throw EmailAlreadyExistException("Email already exists")
        }

        val user = request.toUser()
        user.passwordHash = passwordEncoder.encode(request.password)

        val savedUser = userRepository.save(user)

        return savedUser.toResponse()
    }

    fun validateLogin(request: LoginRequest): User {
        val user = userRepository.findByEmail(request.email)
            .orElseThrow {
                BadCredentialsException("Invalid email or password")
            }

        val storedHash = user.passwordHash
            ?: throw BadCredentialsException("Invalid email or password")

        if (!passwordEncoder.matches(request.password, storedHash)) {
            throw BadCredentialsException("Invalid email or password")
        }

        return user
    }

    @Transactional
    fun updateUser(
        userId: Long,
        request: UpdateUserRequest,
        currentUser: User
    ): UserResponse {

        val isAdmin = currentUser.role == UserRole.ADMIN

        if (!isAdmin && currentUser.id != userId) {
            throw AccessDeniedException(
                "You are not allowed to update this profile"
            )
        }

        val user = userRepository.findById(userId)
            .orElseThrow {
                ResourceNotFoundException("User not found")
            }

        user.name = request.name
        user.age = request.age

        return userRepository.save(user).toResponse()
    }

    fun deleteUser(id: Long): Any {
        val user = userRepository.findById(id).orElseThrow {
            UserNotFoundException("User with id $id not found")
        }
        userRepository.delete(user)
        return "User deleted successfully"
    }

    @Transactional
    fun getUserDetails(id: Long): UserResponse {
        val user = userRepository.findUserWithDetailsById(id).orElseThrow {
            RuntimeException("User not found")
        }
        return user.toResponse()
    }

    @Transactional
    fun searchUsers(
        age: Int?,
        name: String?,
        active: Boolean?,
        email: String?
    ): List<UserResponse> {
        var spec: Specification<User>? = null
        if (age != null) {
            val ageSpec =
                UserSpecification.ageEqual(age)

            spec = ageSpec
        }

        if (!name.isNullOrBlank()) {
            val nameSpec =
                UserSpecification.nameContainer(name)

            spec = spec?.and(nameSpec) ?: nameSpec
        }

        if (active != null) {
            val activeSpec =
                UserSpecification.isActive(active)

            spec = spec?.and(activeSpec) ?: activeSpec
        }

        if(email!=null){
            val emailSpec= UserSpecification.findEmail(email)
            spec=spec?.and(emailSpec)?:emailSpec
        }
        val users = if (spec != null) {
            userRepository.findAll(spec)
        } else {
            userRepository.findAll()
        }
        logger.info("Users found: {}", users)
        return users.map { it.toResponse() }
    }
}
