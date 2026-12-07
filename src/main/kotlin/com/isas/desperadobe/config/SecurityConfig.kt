package com.isas.desperadobe.config

import com.isas.desperadobe.api.ErrorResponse
import com.isas.desperadobe.auth.security.JwtAuthenticationFilter
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import tools.jackson.databind.ObjectMapper

@Configuration
class SecurityConfig(
  private val jwtAuthenticationFilter: JwtAuthenticationFilter,
  private val objectMapper: ObjectMapper,
) {

  @Bean
  fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

  @Bean
  fun securityFilterChain(http: HttpSecurity): SecurityFilterChain =
    http
      .csrf { it.disable() }          // REST stateless -> CSRF tidak relevan
      .httpBasic { it.disable() }     // matikan popup login browser
      .formLogin { it.disable() }     // matikan halaman login default
      .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
      .authorizeHttpRequests {
        it.requestMatchers(
          "/api/auth/register",
          "/api/auth/login",
          "/api/auth/google",
          "/actuator/health",
          "/api/auth/refresh",
          "/api/auth/logout"
        ).permitAll()
        it.anyRequest().authenticated()
      }
      .exceptionHandling {
        it.authenticationEntryPoint { _, res, _ ->
          writeError(res, HttpStatus.UNAUTHORIZED, "Token tidak ada atau tidak valid")
        }
        it.accessDeniedHandler { _, res, _ ->
          writeError(res, HttpStatus.FORBIDDEN, "Akses ditolak")
        }
      }
      .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
      .build()

  private fun writeError(res: HttpServletResponse, status: HttpStatus, message: String) {
    res.status = status.value()
    res.characterEncoding = "UTF-8"
    res.contentType = MediaType.APPLICATION_JSON_VALUE
    res.writer.write(
      objectMapper.writeValueAsString(
        ErrorResponse(
          status = status.value(),
          error = status.reasonPhrase,
          message = message,
        ),
      ),
    )
  }
}