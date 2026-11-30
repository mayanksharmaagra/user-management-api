package com.jrprofessor.usermanagement.service

import com.jrprofessor.usermanagement.dto.request.user.UserResponse
import com.jrprofessor.usermanagement.exception.UserNotFoundException
import com.jrprofessor.usermanagement.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AdminService(
    private val userRepository: UserRepository
) {

    @Transactional(readOnly = true)
    fun getAllUsers(): List<UserResponse> {

        return userRepository.findAll()
            .map { it.toResponse() }
    }

    @Transactional
    fun deleteUser(id: Long) {

        val user = userRepository.findById(id)
            .orElseThrow {
                UserNotFoundException("User with id $id not found")
            }
        user.active = false
        userRepository.save(user)

//        userRepository.delete(user)
    }
}