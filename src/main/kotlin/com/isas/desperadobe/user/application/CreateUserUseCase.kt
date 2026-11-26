package com.isas.desperadobe.user.application

import com.isas.desperadobe.user.domain.EmailAlreadyExistsException
import com.isas.desperadobe.user.domain.User
import com.isas.desperadobe.user.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CreateUserUseCase(
  private val userRepository: UserRepository,
  private val passwordEncoder: PasswordEncoder,
) {
  @Transactional
  fun execute(email: String, name: String, rawPassword: String): User {
    if (userRepository.findByEmail(email) != null) {
      throw EmailAlreadyExistsException(email)
    }

    val passwordHash = checkNotNull(passwordEncoder.encode(rawPassword)) {
      "PasswordEncoder mengembalikan null untuk password non-null"
    }

    val user = User(
      email = email,
      name = name,
      passwordHash = passwordHash,
    )
    return userRepository.saveAndFlush(user)
  }
}