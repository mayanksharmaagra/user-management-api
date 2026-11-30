package com.jrprofessor.usermanagement.repository

import com.jrprofessor.usermanagement.entity.OAuthAccount
import org.springframework.data.jpa.repository.JpaRepository

interface OAuthAccountRepository: JpaRepository<OAuthAccount, Long> {
    fun findByProviderAndProviderUserId(
        provider: String,
        providerUserId: String
    ): OAuthAccount?
}