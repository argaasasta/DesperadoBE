package com.isas.desperadobe.auth.application

import com.isas.desperadobe.auth.domain.AuthenticatedUser
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey

@Service
class JwtService(
  @Value("\${app.jwt.secret}") secret: String,
  @Value("\${app.jwt.expiration}") private val expirationSeconds: Long,
) {
  private val key: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray())

  fun generateToken(userId: UUID, email: String): String {
    val now = Date()
    val expiry = Date(now.time + expirationSeconds * 1000)
    return Jwts.builder()
      .subject(userId.toString())
      .claim("email", email)
      .issuedAt(now)
      .expiration(expiry)
      .signWith(key)
      .compact()
  }

  fun parse(token: String): AuthenticatedUser {
    val claims = Jwts.parser()
      .verifyWith(key)
      .build()
      .parseSignedClaims(token)
      .payload
    return AuthenticatedUser(
      id = UUID.fromString(claims.subject),
      email = claims["email"] as String,
    )
  }
}