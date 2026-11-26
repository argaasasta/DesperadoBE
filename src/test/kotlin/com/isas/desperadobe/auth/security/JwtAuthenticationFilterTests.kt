package com.isas.desperadobe.auth.security

import com.isas.desperadobe.auth.application.JwtService
import com.isas.desperadobe.auth.domain.AuthenticatedUser
import io.jsonwebtoken.JwtException
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import jakarta.servlet.FilterChain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.core.context.SecurityContextHolder
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JwtAuthenticationFilterTests {

  private val jwtService = mockk<JwtService>()
  private val filter = JwtAuthenticationFilter(jwtService)

  @AfterEach
  fun cleanup() = SecurityContextHolder.clearContext()

  @Test
  fun `set authentication kalau token valid`() {
    val user = AuthenticatedUser(UUID.randomUUID(), "a@b.com")
    every { jwtService.parse("TOKEN") } returns user
    val request = MockHttpServletRequest().apply { addHeader("Authorization", "Bearer TOKEN") }
    val chain = mockk<FilterChain>(relaxed = true)

    filter.doFilter(request, MockHttpServletResponse(), chain)

    assertEquals(user, SecurityContextHolder.getContext().authentication?.principal)
    verify { chain.doFilter(any(), any()) }
  }

  @Test
  fun `tidak set authentication kalau token invalid`() {
    every { jwtService.parse("BAD") } throws JwtException("invalid")
    val request = MockHttpServletRequest().apply { addHeader("Authorization", "Bearer BAD") }
    val chain = mockk<FilterChain>(relaxed = true)

    filter.doFilter(request, MockHttpServletResponse(), chain)

    assertNull(SecurityContextHolder.getContext().authentication)
  }

  @Test
  fun `tidak set authentication kalau tanpa header Authorization`() {
    val chain = mockk<FilterChain>(relaxed = true)

    filter.doFilter(MockHttpServletRequest(), MockHttpServletResponse(), chain)

    assertNull(SecurityContextHolder.getContext().authentication)
  }
}