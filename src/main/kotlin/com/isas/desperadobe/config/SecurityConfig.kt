package com.isas.desperadobe.config

import com.isas.desperadobe.auth.security.JwtAuthenticationFilter
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import kotlin.jvm.java

@Configuration
class SecurityConfig(
  private val jwtAuthenticationFilter: JwtAuthenticationFilter,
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
        it.requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
        it.anyRequest().authenticated()
      }
      .exceptionHandling {
        it.authenticationEntryPoint { _, res, _ ->
          res.status = HttpServletResponse.SC_UNAUTHORIZED
          res.characterEncoding = "UTF-8"
          res.contentType = MediaType.APPLICATION_JSON_VALUE
          res.writer.write(
            """{"status":401,"error":"Unauthorized","message":"Token tidak ada atau tidak valid"}""",
          )
        }
        it.accessDeniedHandler { _, res, _ ->
          res.status = HttpServletResponse.SC_FORBIDDEN
          res.characterEncoding = "UTF-8"
          res.contentType = MediaType.APPLICATION_JSON_VALUE
          res.writer.write(
            """{"status":403,"error":"Forbidden","message":"Akses ditolak"}""",
          )
        }
      }
      .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
      .build()
}