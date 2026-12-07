package com.isas.desperadobe.auth.application

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Duration
import java.util.Base64
import java.util.HexFormat
import java.util.UUID

@Service
class RefreshTokenStore(private val redis: StringRedisTemplate) {
  private val random = SecureRandom()
  private val ttl = Duration.ofDays(7)

  private fun key(token: String): String {
    val hash = MessageDigest.getInstance("SHA-256").digest(token.toByteArray(Charsets.UTF_8))
    return "auth:refresh:${HexFormat.of().formatHex(hash)}"
  }

  fun issue(userId: UUID): String {
    val bytes = ByteArray(32).also { random.nextBytes(it) }
    val token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    redis.opsForValue().set(key(token), userId.toString(), ttl)
    return token
  }

  fun consume(token: String): UUID? =
    redis.opsForValue().getAndDelete(key(token))?.let { UUID.fromString(it) }

  fun revoke(token: String) {
    redis.delete(key(token))
  }
}