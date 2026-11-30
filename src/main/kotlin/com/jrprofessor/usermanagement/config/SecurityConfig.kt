package com.jrprofessor.usermanagement.config

import com.jrprofessor.usermanagement.security.JwtAccessDeniedHandler
import com.jrprofessor.usermanagement.security.JwtAuthenticationEntryPoint
import com.jrprofessor.usermanagement.security.JwtAuthenticationFilter
import com.jrprofessor.usermanagement.security.OAuth2AuthenticationSuccessHandler
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.Order
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig(
    private val jwtAuthenticationFilter: JwtAuthenticationFilter,
    private val jwtAuthenticationEntryPoint: JwtAuthenticationEntryPoint,
    private val jwtAccessDeniedHandler: JwtAccessDeniedHandler,
    private val oauth2LoginSuccessHandler: OAuth2AuthenticationSuccessHandler
) {

    // OAuth2 Login Security Chain
    @Bean
    @Order(1)
    fun oauth2SecurityFilterChain(
        http: HttpSecurity
    ): SecurityFilterChain {

        http
            .securityMatcher(
                "/oauth2/**",
                "/login/oauth2/**"
            )
            .csrf { it.disable() }
            .authorizeHttpRequests {
                it.anyRequest().permitAll()
            }
            .sessionManagement {
                it.sessionCreationPolicy(
                    SessionCreationPolicy.IF_REQUIRED
                )
            }
            .oauth2Login {
                it.successHandler(oauth2LoginSuccessHandler)
            }

        return http.build()
    }

    // Existing JWT API Security Chain
    @Bean
    @Order(2)
    fun apiSecurityFilterChain(
        http: HttpSecurity
    ): SecurityFilterChain {

        http
            .securityMatcher("/api/**")
            .csrf { it.disable() }
            .formLogin { it.disable() }
            .httpBasic { it.disable() }
            .sessionManagement {
                it.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            }
            .authorizeHttpRequests {
                it.requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/api/auth/refresh",
                    "/api/auth/logout",
                    "/api/auth/google",
                ).permitAll()

                // Admin APIs: Only ADMIN role
                it.requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                it.anyRequest().authenticated()
            }
            .exceptionHandling {
                it.authenticationEntryPoint(
                    jwtAuthenticationEntryPoint
                )
                it.accessDeniedHandler(
                    jwtAccessDeniedHandler
                )
            }
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter::class.java
            )

        return http.build()
    }
}
