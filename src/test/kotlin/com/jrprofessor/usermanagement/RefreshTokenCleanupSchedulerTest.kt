package com.jrprofessor.usermanagement


import com.jrprofessor.usermanagement.scheduler.RefreshTokenCleanupScheduler
import com.jrprofessor.usermanagement.service.RefreshTokenService
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

class RefreshTokenCleanupSchedulerTest {

    private val refreshTokenService =
        mock(RefreshTokenService::class.java)

    private val scheduler =
        RefreshTokenCleanupScheduler(refreshTokenService)

    @Test
    fun `should delete expired refresh tokens`() {
        `when`(refreshTokenService.deleteExpiredTokens())
            .thenReturn(5)

        scheduler.cleanupExpiredTokens()

        verify(refreshTokenService).deleteExpiredTokens()
    }
}