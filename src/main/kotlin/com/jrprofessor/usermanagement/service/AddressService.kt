package com.jrprofessor.usermanagement.service

import com.jrprofessor.usermanagement.dto.request.address.AddressResponse
import com.jrprofessor.usermanagement.dto.request.address.CreateAddressRequest
import com.jrprofessor.usermanagement.dto.request.address.UpdateAddressRequest
import com.jrprofessor.usermanagement.entity.Address
import com.jrprofessor.usermanagement.entity.User
import com.jrprofessor.usermanagement.exception.ResourceNotFoundException
import com.jrprofessor.usermanagement.exception.UserNotFoundException
import com.jrprofessor.usermanagement.repository.AddressRepository
import com.jrprofessor.usermanagement.repository.UserRepository
import jakarta.transaction.Transactional
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service

@Service
class AddressService(val userRepository: UserRepository,
                     val addressRepository: AddressRepository) {

    private fun getCurrentUser(): User {
        val authentication =
            SecurityContextHolder.getContext().authentication

        return authentication?.principal as? User
            ?: throw AccessDeniedException("Unauthenticated user")
    }

    private fun isAdmin(): Boolean {
        return SecurityContextHolder.getContext()
            .authentication
            ?.authorities
            ?.any { it.authority == "ROLE_ADMIN" } == true
    }
    @Transactional
    fun addAddress(
        userId: Long,
        request: CreateAddressRequest
    ): AddressResponse {

        val currentUser = getCurrentUser()

        if (!isAdmin() && currentUser.id != userId) {
            throw AccessDeniedException(
                "You cannot add address for another user"
            )
        }

        val user = userRepository.findById(userId)
            .orElseThrow {
                UserNotFoundException("User not found")
            }

        val address = Address(
            city = request.city,
            state = request.state,
            country = request.country,
            postalCode = request.postalCode,
            addressType = request.addressType,
            addressLine = request.addressLine
        )

        user.addAddress(address)

        return address.toResponse()
    }

    @Transactional
    fun updateAddress(
        addressId: Long,
        request: UpdateAddressRequest
    ): AddressResponse {

        val currentUser = getCurrentUser()

        val address = addressRepository.findById(addressId)
            .orElseThrow {
                ResourceNotFoundException(
                    "Address not found with id: $addressId"
                )
            }

        val addressOwnerId = address.user?.id
            ?: throw IllegalStateException("Address has no owner")

        if (!isAdmin() && currentUser.id != addressOwnerId) {
            throw AccessDeniedException(
                "You are not allowed to update this address"
            )
        }

        address.addressLine = request.addressLine
        address.city = request.city
        address.state = request.state
        address.country = request.country
        address.postalCode = request.postalCode
        address.addressType = request.addressType

        return addressRepository.save(address).toResponse()
    }
    @Transactional
    fun getUserAddresses(userId: Long): List<AddressResponse> {

        val authentication =
            SecurityContextHolder.getContext().authentication

        val currentUser = authentication?.principal as User
        val currentUserId = currentUser.id!!

        val isAdmin = authentication.authorities.any {
            it.authority == "ROLE_ADMIN"
        }

        if (!isAdmin && currentUserId != userId) {
            throw AccessDeniedException(
                "You are not allowed to access this user's addresses"
            )
        }

        if (!userRepository.existsById(userId)) {
            throw UserNotFoundException(
                "User with id $userId not found"
            )
        }

        return addressRepository.findAllByUserId(userId)
            .map { it.toResponse() }
    }

    @Transactional
    fun deleteAddress(addressId: Long) {

        val authentication =
            SecurityContextHolder.getContext().authentication

        val currentUser = authentication?.principal as User
        val currentUserId = currentUser.id!!

        val isAdmin = authentication.authorities.any {
            it.authority == "ROLE_ADMIN"
        }

        val address = addressRepository.findById(addressId)
            .orElseThrow {
                ResourceNotFoundException(
                    "Address with id $addressId not found"
                )
            }

        val addressOwnerId = address.user?.id!!

        if (!isAdmin && currentUserId != addressOwnerId) {
            throw AccessDeniedException(
                "You are not allowed to delete this address"
            )
        }

        addressRepository.delete(address)
    }
}