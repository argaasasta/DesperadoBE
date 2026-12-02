package com.isas.desperadobe.auth.application

import com.isas.desperadobe.auth.domain.InvalidCredentialsException
import com.isas.desperadobe.user.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class LoginUseCase(
  private val userRepository: UserRepository,
  private val passwordEncoder: PasswordEncoder,
  private val jwtService: JwtService,
) {
  @Transactional(readOnly = true)
  fun execute(email: String, rawPassword: String): String {
    val user = userRepository.findByEmail(email)
      ?: throw InvalidCredentialsException()

    // Akun Google tidak punya password -> tidak bisa login lewat jalur ini.
    val passwordHash = user.passwordHash
      ?: throw InvalidCredentialsException()

    if (!passwordEncoder.matches(rawPassword, passwordHash)) {
      throw InvalidCredentialsException()
    }

    return jwtService.generateToken(user.id!!, user.email)
  }
}