package com.jrprofessor.usermanagement.security

import com.jrprofessor.usermanagement.repository.UserRepository
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.io.IOException

@Component
class JwtAuthenticationFilter(
    private val jwtService: JwtService,
    private val userRepository: UserRepository
) : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authHeader = request.getHeader("Authorization")//Bearer token


        println("REQUEST URI: ${request.requestURI}")
        println("AUTH HEADER PRESENT: ${authHeader != null}")
        println("AUTH HEADER PREFIX: ${authHeader?.take(7)}")
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response)
            return
        }
        val token = authHeader.substring(7)//remove "Bearer "
        if (!jwtService.isTokenValid(token)) {
            println("JWT VALIDATION: FAILED")
            filterChain.doFilter(request, response)
            return
        }
        println("JWT VALIDATION: SUCCESS")
        val userId = jwtService.extractUserId(token)//extract user id from token
        val user = userRepository.findById(userId)
            .orElse(null)

        if (user == null || !user.active) {
            filterChain.doFilter(request, response)
            return
        }

        val authorities = listOf(
            SimpleGrantedAuthority("ROLE_${user.role.name}")
        )

        println("JWT USER ROLE: ${user.role}")
        println("JWT AUTHORITIES: $authorities")


        val authentication = UsernamePasswordAuthenticationToken(
            user,
            null,
            authorities
        )

        SecurityContextHolder.getContext().authentication = authentication

        try {
            filterChain.doFilter(request, response)//continue the filter chain
        } finally {
            SecurityContextHolder.clearContext()
        }
    }
}