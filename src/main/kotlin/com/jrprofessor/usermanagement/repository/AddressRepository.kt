package com.jrprofessor.usermanagement.repository

import com.jrprofessor.usermanagement.entity.Address
import org.springframework.data.jpa.repository.JpaRepository

interface AddressRepository: JpaRepository<Address, Long>{
    fun findAllByUserId(userId: Long): List<Address>
}