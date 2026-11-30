package com.jrprofessor.usermanagement.repository

import com.jrprofessor.usermanagement.entity.RefreshToken
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

interface RefreshTokenRepository : JpaRepository<RefreshToken, Long> {
    fun findByTokenHash(tokenHash: String): RefreshToken?

    fun findAllByUser_Id(userId: Long): List<RefreshToken>

    @Modifying
    @Query("""
    DELETE FROM RefreshToken r
    WHERE r.expiresAt < :now""")
    fun deleteAllExpiredTokens(
        @Param("now") now: LocalDateTime
    ): Int
}