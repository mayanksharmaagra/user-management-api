package com.jrprofessor.usermanagement.scheduler

import com.jrprofessor.usermanagement.service.RefreshTokenService
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class RefreshTokenCleanupScheduler(
    private val refreshTokenService: RefreshTokenService
) {

    @Scheduled(cron = "0 0 2 * * *") //
    fun cleanupExpiredTokens() {
        val deletedCount = refreshTokenService.deleteExpiredTokens()

        println("Expired refresh tokens deleted: $deletedCount")
    }


}