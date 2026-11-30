package com.jrprofessor.usermanagement.security

import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import javax.crypto.SecretKey
import com.jrprofessor.usermanagement.entity.User
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import java.util.Date

@Service
class JwtService(
    @Value("\${jwt.secret}") private val jwtSecret: String,
    @Value("\${jwt.access-token-expiration}") val tokenExpiration: Long,
) {
    private val signingKey: SecretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret))

    fun generateAccessToken(user: User): String {
        val now = Date()
        return Jwts.builder()
            .subject(requireNotNull(user.id).toString())
            .claim("role",user.role.name)
            .issuedAt(now)
            .expiration(Date(now.time + tokenExpiration))
            .signWith(signingKey)
            .compact()
    }

    private fun extractAllClaims(token: String): Claims {
        return Jwts.parser()
            .verifyWith(signingKey)
            .build()
            .parseSignedClaims(token)
            .payload
    }

    fun extractUserId(token: String): Long {
        return extractAllClaims(token).subject.toLong()
    }

    fun isTokenValid(token: String): Boolean {
        return try {
            extractAllClaims(token)
            true
        } catch (e: Exception) {
            false
        }
    }
}