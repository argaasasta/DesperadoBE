package com.isas.desperadobe.user.application

import com.isas.desperadobe.user.domain.EmailAlreadyExistsException
import com.isas.desperadobe.user.domain.User
import com.isas.desperadobe.user.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.security.crypto.password.PasswordEncoder

class CreateUserUseCaseTests {
  private val userRepository = mockk<UserRepository>()
  private val passwordEncoder = mockk<PasswordEncoder>()
  private val createUserUseCase = CreateUserUseCase(userRepository, passwordEncoder)

  @Test
  fun `menyimpan user dengan password yang sudah di-hash`() {
    every { userRepository.findByEmail("arga@example.com") } returns null
    every { passwordEncoder.encode("rahasia123") } returns "HASHED"
    every { userRepository.saveAndFlush(any()) } returns
        User(email = "arga@example.com", name = "Arga", passwordHash = "HASHED")

    createUserUseCase.execute("arga@example.com", "Arga", "rahasia123")

    verify { userRepository.saveAndFlush(match { it.passwordHash == "HASHED" }) }
  }

  @Test
  fun `throw kalau email sudah terdaftar`() {
    every { userRepository.findByEmail("arga@example.com") } returns
        User(email = "arga@example.com", name = "Arga", passwordHash = "x")

    assertThatThrownBy {
      createUserUseCase.execute("arga@example.com", "Arga", "rahasia123")
    }.isInstanceOf(EmailAlreadyExistsException::class.java)

    verify(exactly = 0) { userRepository.saveAndFlush(any()) }
  }
}