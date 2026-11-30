package com.jrprofessor.usermanagement.service

import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.jrprofessor.usermanagement.dto.response.VerifiedGoogleUser
import com.jrprofessor.usermanagement.exception.GoogleTokenVerificationException
import org.springframework.stereotype.Service
import java.io.IOException
import java.security.GeneralSecurityException

@Service
class GoogleTokenService(
    private val googleIdTokenVerifier: GoogleIdTokenVerifier
) {

    fun verifyGoogleToken(idToken: String): VerifiedGoogleUser {

        val googleIdToken = try {
            googleIdTokenVerifier.verify(idToken)
        } catch (ex: GeneralSecurityException) {
            throw GoogleTokenVerificationException(
                "Unable to verify Google ID token",
                ex
            )
        } catch (ex: IOException) {
            throw GoogleTokenVerificationException(
                "Google token verification service is unavailable",
                ex
            )
        }

        if (googleIdToken == null) {
            throw GoogleTokenVerificationException(
                "Invalid or expired Google ID token"
            )
        }

        val payload = googleIdToken.payload

        val subject = payload.subject
        val email = payload.email

        if (subject.isNullOrBlank()) {
            throw GoogleTokenVerificationException(
                "Google account subject is missing"
            )
        }

        if (email.isNullOrBlank()) {
            throw GoogleTokenVerificationException(
                "Google account email is missing"
            )
        }

        if (payload.emailVerified != true) {
            throw GoogleTokenVerificationException(
                "Google email is not verified"
            )
        }

        val name = payload["name"] as? String

        return VerifiedGoogleUser(
            subject = subject,
            email = email,
            name = name
        )
    }
}