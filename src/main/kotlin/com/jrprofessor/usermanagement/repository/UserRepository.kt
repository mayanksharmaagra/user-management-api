package com.jrprofessor.usermanagement.repository

import com.jrprofessor.usermanagement.entity.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface UserRepository : JpaRepository<User, Long>, JpaSpecificationExecutor<User>{
    fun existsByEmail(email: String): Boolean
    fun findByEmail(email: String): Optional<User>

    @EntityGraph(
        attributePaths = ["profile", "addresses"]
    )
    fun findUserWithDetailsById(id: Long): Optional<User>

}