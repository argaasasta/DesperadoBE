package com.isas.desperadobe.auth.application

import com.isas.desperadobe.auth.domain.GoogleIdentity
import com.isas.desperadobe.auth.domain.InvalidCredentialsException
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.stereotype.Service

@Service
class GoogleTokenVerifier(
  private val googleJwtDecoder: JwtDecoder,
) {
  fun verify(idToken: String): GoogleIdentity {
    val jwt = googleJwtDecoder.decode(idToken)   // verifikasi signature, iss, exp, aud

    val emailVerified = jwt.getClaim<Boolean>("email_verified") ?: false
    if (!emailVerified) {
      throw InvalidCredentialsException()
    }

    val email = jwt.getClaim<String>("email")
      ?: throw InvalidCredentialsException()

    return GoogleIdentity(
      sub = checkNotNull(jwt.subject),
      email = email,
      name = jwt.getClaim<String>("name") ?: email,
    )
  }
}