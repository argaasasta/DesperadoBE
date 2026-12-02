package com.isas.desperadobe.auth.application

import com.isas.desperadobe.auth.domain.InvalidCredentialsException
import com.isas.desperadobe.user.domain.User
import com.isas.desperadobe.user.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.security.crypto.password.PasswordEncoder
import java.util.UUID
import kotlin.test.assertEquals

class LoginUseCaseTests {

  private val userRepository = mockk<UserRepository>()
  private val passwordEncoder = mockk<PasswordEncoder>()
  private val jwtService = mockk<JwtService>()
  private val useCase = LoginUseCase(userRepository, passwordEncoder, jwtService)

  @Test
  fun `mengembalikan token kalau kredensial valid`() {
    val id = UUID.randomUUID()
    val user = User(email = "a@b.com", name = "A", passwordHash = "HASH")
    user.id = id
    every { userRepository.findByEmail("a@b.com") } returns user
    every { passwordEncoder.matches("rahasia", "HASH") } returns true
    every { jwtService.generateToken(id, "a@b.com") } returns "TOKEN"

    assertEquals("TOKEN", useCase.execute("a@b.com", "rahasia"))
  }

  @Test
  fun `throw InvalidCredentialsException kalau email tidak ada`() {
    every { userRepository.findByEmail("x@y.com") } returns null

    assertThrows<InvalidCredentialsException> {
      useCase.execute("x@y.com", "apa saja")
    }
  }

  @Test
  fun `throw InvalidCredentialsException kalau password salah`() {
    val user = User(email = "a@b.com", name = "A", passwordHash = "HASH")
    user.id = UUID.randomUUID()
    every { userRepository.findByEmail("a@b.com") } returns user
    every { passwordEncoder.matches("salah", "HASH") } returns false

    assertThrows<InvalidCredentialsException> {
      useCase.execute("a@b.com", "salah")
    }
  }

  @Test
  fun `throw InvalidCredentialsException kalau user tidak punya password (akun Google)`() {
    val user = User(email = "a@b.com", name = "A", passwordHash = null)
    user.id = UUID.randomUUID()
    every { userRepository.findByEmail("a@b.com") } returns user

    assertThrows<InvalidCredentialsException> {
      useCase.execute("a@b.com", "apa saja")
    }
  }
}