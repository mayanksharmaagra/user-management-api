package com.jrprofessor.usermanagement.service

import com.jrprofessor.usermanagement.dto.request.user.UserResponse
import com.jrprofessor.usermanagement.dto.response.PageApiResponse
import com.jrprofessor.usermanagement.entity.User
import com.jrprofessor.usermanagement.exception.UserNotFoundException
import com.jrprofessor.usermanagement.repository.UserRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AdminService(
    private val userRepository: UserRepository
) {

    @Transactional(readOnly = true)
    fun getAllUsers(page: Int, size: Int): Page<User> {

        require(page >= 0) {
            "Page must be greater than or equal to 0"
        }

        require(size in 1..100) {
            "Page size must be between 1 and 100"
        }

        val pageable = PageRequest.of(page, size)


        return userRepository.findAll(pageable)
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