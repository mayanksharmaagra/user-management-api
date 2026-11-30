package com.jrprofessor.usermanagement.service

import com.jrprofessor.usermanagement.entity.RefreshToken
import com.jrprofessor.usermanagement.entity.User
import com.jrprofessor.usermanagement.repository.RefreshTokenRepository
import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Base64

@Service
class RefreshTokenService(
    @Value("\${jwt.refresh-token-expiration}")
    val refreshTokenExpiration: Long,
    val refreshTokenRepository: RefreshTokenRepository
) {
    private val secureRandom = SecureRandom()// Random number generator

    fun generateToken(): String {
        val randomBytes = ByteArray(64)
        secureRandom.nextBytes(randomBytes)
        return Base64
            .getUrlEncoder()
            .withoutPadding()
            .encodeToString(randomBytes)
    }

    fun hashToken(token: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(token.toByteArray(Charsets.UTF_8))

        return hashBytes.joinToString("") { byte ->
            "%02x".format(byte)
        }
    }

    fun calculateExpireDate(): LocalDateTime {
        return LocalDateTime.now().plusNanos(refreshTokenExpiration * 1_000_000)//
    }

    @Transactional
    fun createRefreshToken(user: User): String {

        // Generate raw refresh token
        val token = generateToken()

        // Hash the token
        val tokenHash = hashToken(token)

        // Calculate expiry
        val expiresAt = calculateExpireDate()

        // Create entity
        val refreshToken = RefreshToken(
            user = user,
            tokenHash = tokenHash,
            expiresAt = expiresAt
        )

        // Save hashed token in database
        refreshTokenRepository.save(refreshToken)

        // Return original token to client
        return token
    }

    fun findByToken(token: String): RefreshToken? {
        val tokenHash = hashToken(token)
        return refreshTokenRepository.findByTokenHash(tokenHash)
    }

    fun validateRefreshToken(token: String): RefreshToken? {
        val refreshToken = findByToken(token)
            ?: return null
        if (refreshToken.revoked) {
            return null
        }
        if (!refreshToken.expiresAt.isAfter(LocalDateTime.now())) {
            return null
        }
        return refreshToken
    }

    @Transactional
    fun revokeRefreshToken(token: String): Boolean {

        val refreshToken = findByToken(token)
            ?: return false

        if (refreshToken.revoked) {
            return false
        }

        refreshToken.revoked = true

        refreshTokenRepository.save(refreshToken)

        return true
    }

    @Transactional
    fun revokeAllUserTokens(userId: Long) {

        val refreshTokens = refreshTokenRepository.findAllByUser_Id(userId)

        refreshTokens.forEach { token ->
            token.revoked = true
        }

        refreshTokenRepository.saveAll(refreshTokens)
    }
    @Transactional
    fun deleteExpiredTokens(): Int {
        return refreshTokenRepository.deleteAllExpiredTokens(
            LocalDateTime.now()
        )
    }
}