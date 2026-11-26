package com.isas.desperadobe.auth.security

import com.isas.desperadobe.auth.application.JwtService
import io.jsonwebtoken.JwtException
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
  private val jwtService: JwtService,
) : OncePerRequestFilter() {

  override fun doFilterInternal(
    request: HttpServletRequest,
    response: HttpServletResponse,
    filterChain: FilterChain,
  ) {
    val header = request.getHeader("Authorization")
    if (header != null && header.startsWith("Bearer ")) {
      val token = header.removePrefix("Bearer ").trim()
      try {
        val user = jwtService.parse(token)
        val authentication = UsernamePasswordAuthenticationToken(
          user,           // principal = identitas kita
          null,           // credentials (tidak dipakai)
          emptyList(),    // authorities/role (belum ada)
        ).apply {
          details = WebAuthenticationDetailsSource().buildDetails(request)
        }
        SecurityContextHolder.getContext().authentication = authentication
      } catch (ex: JwtException) {
        // token invalid/expired -> bersihkan, biar nanti kena 401
        SecurityContextHolder.clearContext()
      }
    }
    filterChain.doFilter(request, response)
  }
}