package com.jrprofessor.usermanagement

import com.jrprofessor.usermanagement.repository.RefreshTokenRepository
import com.jrprofessor.usermanagement.service.RefreshTokenService
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.junit.jupiter.MockitoExtension
import java.time.Duration
import java.time.LocalDateTime
import com.jrprofessor.usermanagement.entity.RefreshToken
import com.jrprofessor.usermanagement.entity.User
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.kotlin.whenever


@ExtendWith(MockitoExtension::class)
class RefreshTokenServiceTest {

    @Mock
    private lateinit var refreshTokenRepository: RefreshTokenRepository

    private lateinit var refreshTokenService: RefreshTokenService

    @BeforeEach
    fun setUp() {
        refreshTokenService = RefreshTokenService(
            refreshTokenExpiration = 604800000L,
            refreshTokenRepository = refreshTokenRepository
        )
    }

    @Test
    fun `should generate a non-empty token`() {
        val token = refreshTokenService.generateToken()

        assertNotNull(token)
        assertTrue(token.isNotBlank())
    }

    @Test
    fun `should generate unique tokens`() {
        val token1 = refreshTokenService.generateToken()
        val token2 = refreshTokenService.generateToken()

        assertNotEquals(token1, token2)
    }

    @Test
    fun `should generate a 64 character SHA-256 hash`() {
        val token = refreshTokenService.generateToken()

        val hash = refreshTokenService.hashToken(token)

        assertEquals(64, hash.length)
        assertTrue(hash.matches(Regex("^[a-f0-9]{64}$")))
    }

    @Test
    fun `should generate same hash for same token`() {
        val token = "sample-refresh-token"

        val hash1 = refreshTokenService.hashToken(token)
        val hash2 = refreshTokenService.hashToken(token)

        assertEquals(hash1, hash2)
    }

    @Test
    fun `should generate different hashes for different tokens`() {
        val hash1 = refreshTokenService.hashToken("token-one")
        val hash2 = refreshTokenService.hashToken("token-two")

        assertNotEquals(hash1, hash2)
    }

    @Test
    fun `should calculate refresh token expiry date correctly`() {
        val beforeCalculation = LocalDateTime.now()

        val expiryDate = refreshTokenService.calculateExpireDate()

        val afterCalculation = LocalDateTime.now()

        val expectedMinimum = beforeCalculation.plusDays(7)
        val expectedMaximum = afterCalculation.plusDays(7)

        assertFalse(expiryDate.isBefore(expectedMinimum))
        assertFalse(expiryDate.isAfter(expectedMaximum))
    }

    @Test
    fun `should save hashed refresh token in database`(){
        val user=mock(User::class.java)
        val beforeCreation= LocalDateTime.now()
        val rawToken=refreshTokenService.createRefreshToken(user)
        val afterCreation= LocalDateTime.now()
        // Capture saved entity
        val tokenCaptor = ArgumentCaptor.forClass(
            RefreshToken::class.java
        )
        verify(refreshTokenRepository).save(tokenCaptor.capture())
        val savedToken=tokenCaptor.value

        assertNotNull(rawToken)
        assertTrue(rawToken.isNotBlank())

        // Assert: Only hashed token is saved
        assertEquals(
            refreshTokenService.hashToken(rawToken),
            savedToken.tokenHash
        )

        assertNotEquals(rawToken, savedToken.tokenHash)

        // Assert: Correct user is associated
        assertSame(user, savedToken.user)

        // Assert: Expiry is approximately 7 days
        assertFalse(
            savedToken.expiresAt.isBefore(
                beforeCreation.plusDays(7)
            )
        )

        assertFalse(
            savedToken.expiresAt.isAfter(
                afterCreation.plusDays(7)
            )
        )

        // Assert: Token is not revoked initially
        assertFalse(savedToken.revoked)
    }
    @Test
    fun `should find refresh token by raw token`() {

        val rawToken = "sample-refresh-token"
        val tokenHash = refreshTokenService.hashToken(rawToken)

        val user = mock(User::class.java)

        val refreshToken = RefreshToken(
            user = user,
            tokenHash = tokenHash,
            expiresAt = LocalDateTime.now().plusDays(7)
        )

        whenever(
            refreshTokenRepository.findByTokenHash(tokenHash)
        ).thenReturn(refreshToken)

        val result = refreshTokenService.findByToken(rawToken)

        assertNotNull(result)
        assertEquals(tokenHash, result?.tokenHash)
    }

    @Test
    fun `should return null when token does not exist`() {

        val rawToken = "unknown-token"
        val tokenHash = refreshTokenService.hashToken(rawToken)

        whenever(
            refreshTokenRepository.findByTokenHash(tokenHash)
        ).thenReturn(null)

        val result = refreshTokenService.validateRefreshToken(rawToken)

        assertNull(result)
    }
    @Test
    fun `should reject revoked refresh token`() {

        val rawToken = "revoked-token"
        val tokenHash = refreshTokenService.hashToken(rawToken)

        val refreshToken = RefreshToken(
            user = mock(User::class.java),
            tokenHash = tokenHash,
            expiresAt = LocalDateTime.now().plusDays(7),
            revoked = true
        )

        whenever(
            refreshTokenRepository.findByTokenHash(tokenHash)
        ).thenReturn(refreshToken)

        val result = refreshTokenService.validateRefreshToken(rawToken)

        assertNull(result)
    }
    @Test
    fun `should reject expired refresh token`() {

        val rawToken = "expired-token"
        val tokenHash = refreshTokenService.hashToken(rawToken)

        val refreshToken = RefreshToken(
            user = mock(User::class.java),
            tokenHash = tokenHash,
            expiresAt = LocalDateTime.now().minusDays(1)
        )

        whenever(
            refreshTokenRepository.findByTokenHash(tokenHash)
        ).thenReturn(refreshToken)

        val result = refreshTokenService.validateRefreshToken(rawToken)

        assertNull(result)
    }
    @Test
    fun `should accept valid refresh token`() {

        val rawToken = "valid-token"
        val tokenHash = refreshTokenService.hashToken(rawToken)

        val refreshToken = RefreshToken(
            user = mock(User::class.java),
            tokenHash = tokenHash,
            expiresAt = LocalDateTime.now().plusDays(7)
        )

        whenever(
            refreshTokenRepository.findByTokenHash(tokenHash)
        ).thenReturn(refreshToken)

        val result = refreshTokenService.validateRefreshToken(rawToken)

        assertNotNull(result)
        assertEquals(tokenHash, result?.tokenHash)
    }
    @Test
    fun `should revoke refresh token`() {

        val rawToken = "token-to-revoke"
        val tokenHash = refreshTokenService.hashToken(rawToken)

        val refreshToken = RefreshToken(
            user = mock(User::class.java),
            tokenHash = tokenHash,
            expiresAt = LocalDateTime.now().plusDays(7)
        )

        whenever(
            refreshTokenRepository.findByTokenHash(tokenHash)
        ).thenReturn(refreshToken)

        val result = refreshTokenService.revokeRefreshToken(rawToken)

        assertTrue(result)
        assertTrue(refreshToken.revoked)

        verify(refreshTokenRepository).save(refreshToken)
    }
    @Test
    fun `should not revoke already revoked token`() {

        val rawToken = "already-revoked-token"
        val tokenHash = refreshTokenService.hashToken(rawToken)

        val refreshToken = RefreshToken(
            user = mock(User::class.java),
            tokenHash = tokenHash,
            expiresAt = LocalDateTime.now().plusDays(7),
            revoked = true
        )

        whenever(
            refreshTokenRepository.findByTokenHash(tokenHash)
        ).thenReturn(refreshToken)

        val result = refreshTokenService.revokeRefreshToken(rawToken)

        assertFalse(result)

        verify(refreshTokenRepository, never()).save(refreshToken)
    }
    @Test
    fun `should revoke all refresh tokens of user`() {

        val userId = 1L

        val user = mock(User::class.java)

        val token1 = RefreshToken(
            user = user,
            tokenHash = "hash-one",
            expiresAt = LocalDateTime.now().plusDays(7)
        )

        val token2 = RefreshToken(
            user = user,
            tokenHash = "hash-two",
            expiresAt = LocalDateTime.now().plusDays(7)
        )

        whenever(
            refreshTokenRepository.findAllByUser_Id(userId)
        ).thenReturn(listOf(token1, token2))

        refreshTokenService.revokeAllUserTokens(userId)

        assertTrue(token1.revoked)
        assertTrue(token2.revoked)

        verify(refreshTokenRepository).saveAll(listOf(token1, token2))
    }
}
