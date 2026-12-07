package com.isas.desperadobe.auth.application

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.data.redis.core.script.DefaultRedisScript
import org.springframework.stereotype.Service

class LoginRateLimitExceededException : RuntimeException()

@Service
class LoginRateLimiter(private val redis: StringRedisTemplate) {
  private val countAttempt = DefaultRedisScript(
    """
    local count = redis.call('INCR', KEYS[1])
    if count == 1 then
      redis.call('EXPIRE', KEYS[1], ARGV[1])
    end
    return count
    """.trimIndent(),
    Long::class.javaObjectType,
  )

  fun check(ip: String) {
    val count = checkNotNull(redis.execute(countAttempt, listOf("ratelimit:login:$ip"), "60"))
    if (count > 5) throw LoginRateLimitExceededException()
  }
}