package com.jrprofessor.usermanagement.service

import com.jrprofessor.usermanagement.entity.OAuthAccount
import com.jrprofessor.usermanagement.entity.User
import com.jrprofessor.usermanagement.repository.OAuthAccountRepository
import com.jrprofessor.usermanagement.repository.UserRepository
import jakarta.transaction.Transactional
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.stereotype.Service

@Service
class OAuth2AccountService(
    private val oauthAccountRepository: OAuthAccountRepository,
    private val userRepository: UserRepository
) {


    @Transactional
    fun findOrCreateGoogleUser(oidcUser: OidcUser): User {

        val subject = oidcUser.subject
            ?: throw IllegalArgumentException("Google subject is missing")

        val email = oidcUser.email
            ?: throw IllegalArgumentException("Google email is missing")

        return findOrCreateGoogleUser(
            subject = subject,
            email = email,
            emailVerified = oidcUser.emailVerified == true,
            name = oidcUser.fullName ?: oidcUser.givenName
        )
    }

    @Transactional
    fun findOrCreateGoogleUser(
        subject: String,
        email: String,
        emailVerified: Boolean,
        name: String?
    ): User {

        if (!emailVerified) {
            throw IllegalArgumentException(
                "Google email is not verified"
            )
        }

        // 1. Find existing Google account
        val existingAccount =
            oauthAccountRepository.findByProviderAndProviderUserId(
                "GOOGLE",
                subject
            )

        if (existingAccount != null) {
            if (!existingAccount.user.active) {
                throw IllegalStateException("User account is inactive")
            }

            return existingAccount.user
        }

        // 2. Find existing application account by email
        val existingUser = userRepository
            .findByEmail(email)
            .orElse(null)

        if (existingUser != null) {

            if (!existingUser.active) {
                throw IllegalStateException("User account is inactive")
            }

            return linkGoogleAccount(existingUser, subject)
        }

        // 3. Create new application user
        val newUser = User(
            name = name ?: email,
            email = email,
            passwordHash = null,
            age = 0,
            active = true
        )

        val savedUser = userRepository.save(newUser)

        // 4. Save Google account mapping
        oauthAccountRepository.save(
            OAuthAccount(
                user = savedUser,
                provider = "GOOGLE",
                providerUserId = subject
            )
        )

        return savedUser
    }

    private fun linkGoogleAccount(
        user: User,
        googleSubject: String
    ): User {

        val existingOAuth =
            oauthAccountRepository.findByProviderAndProviderUserId(
                "GOOGLE",
                googleSubject
            )

        if (existingOAuth != null) {

            if (existingOAuth.user.id != user.id) {
                throw IllegalStateException(
                    "Google account is already linked to a different user"
                )
            }

            return user
        }

        oauthAccountRepository.save(
            OAuthAccount(
                user = user,
                provider = "GOOGLE",
                providerUserId = googleSubject
            )
        )

        return user
    }

    private fun createGoogleUser(
        oidcUser: OidcUser,
        email: String
    ): User {
        val name = oidcUser.fullName ?: oidcUser.givenName ?: email
        return User(
            name = name,
            email = email,
            passwordHash = null,
            age = 0,
            active = true
        )
    }
}