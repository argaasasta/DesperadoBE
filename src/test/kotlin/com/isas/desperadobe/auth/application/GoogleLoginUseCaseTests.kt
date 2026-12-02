package com.isas.desperadobe.auth.application

import com.isas.desperadobe.auth.domain.GoogleIdentity
import com.isas.desperadobe.user.domain.EmailAlreadyExistsException
import com.isas.desperadobe.user.domain.User
import com.isas.desperadobe.user.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID
import kotlin.test.assertEquals

class GoogleLoginUseCaseTests {

  private val googleTokenVerifier = mockk<GoogleTokenVerifier>()
  private val userRepository = mockk<UserRepository>()
  private val jwtService = mockk<JwtService>()
  private val useCase = GoogleLoginUseCase(googleTokenVerifier, userRepository, jwtService)

  @Test
  fun `login Google untuk user baru membuat user dan mengembalikan token`() {
    val identity = GoogleIdentity(sub = "sub123", email = "g@b.com", name = "G")
    every { googleTokenVerifier.verify("TOKEN") } returns identity
    every { userRepository.findByGoogleSub("sub123") } returns null
    every { userRepository.findByEmail("g@b.com") } returns null
    every { userRepository.saveAndFlush(any<User>()) } answers {
      firstArg<User>().apply { id = UUID.randomUUID() }
    }
    every { jwtService.generateToken(any(), "g@b.com") } returns "JWT"

    assertEquals("JWT", useCase.execute("TOKEN"))
  }

  @Test
  fun `login user yang sudah login Google sebelumnya langsung dapat token`() {
    val identity = GoogleIdentity(sub = "sub123", email = "g@b.com", name = "G")
    val existing = User(email = "g@b.com", name = "G", passwordHash = null, googleSub = "sub123")
    existing.id = UUID.randomUUID()
    every { googleTokenVerifier.verify("TOKEN") } returns identity
    every { userRepository.findByGoogleSub("sub123") } returns existing
    every { jwtService.generateToken(existing.id!!, "g@b.com") } returns "JWT"

    assertEquals("JWT", useCase.execute("TOKEN"))
    verify(exactly = 0) { userRepository.findByEmail(any()) }
  }

  @Test
  fun `tolak kalau email sudah dipakai akun lokal (perlu login manual)`() {
    val identity = GoogleIdentity(sub = "sub123", email = "a@b.com", name = "A")
    val localUser = User(email = "a@b.com", name = "A", passwordHash = "HASH")
    every { googleTokenVerifier.verify("TOKEN") } returns identity
    every { userRepository.findByGoogleSub("sub123") } returns null
    every { userRepository.findByEmail("a@b.com") } returns localUser

    assertThrows<EmailAlreadyExistsException> { useCase.execute("TOKEN") }
    verify(exactly = 0) { userRepository.saveAndFlush(any<User>()) }
  }
}