package com.isas.desperadobe.auth.application

import com.isas.desperadobe.auth.domain.AuthenticatedUser
import com.isas.desperadobe.user.domain.EmailAlreadyExistsException
import com.isas.desperadobe.user.domain.User
import com.isas.desperadobe.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class GoogleLoginUseCase(
  private val googleTokenVerifier: GoogleTokenVerifier,
  private val userRepository: UserRepository,
) {
  @Transactional
  fun execute(idToken: String): AuthenticatedUser {
    val identity = googleTokenVerifier.verify(idToken)

    // 1. Sudah pernah login Google? -> langsung masuk.
    val existingBySub = userRepository.findByGoogleSub(identity.sub)
    if (existingBySub != null) {
      return AuthenticatedUser(existingBySub.id!!, existingBySub.email)
    }

    // 2. Belum pernah login Google, tapi email sudah dipakai akun lokal.
    //    Keputusan: tolak -> user harus login manual (register kita belum
    //    verifikasi kepemilikan email).
    if (userRepository.findByEmail(identity.email) != null) {
      throw EmailAlreadyExistsException(identity.email)
    }

    // 3. Benar-benar user baru.
    val user = userRepository.saveAndFlush(
      User(
        email = identity.email,
        name = identity.name,
        passwordHash = null,
        googleSub = identity.sub,
      ),
    )
    return AuthenticatedUser(user.id!!, user.email)
  }
}