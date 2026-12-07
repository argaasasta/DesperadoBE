package com.isas.desperadobe.note.cache

import com.isas.desperadobe.note.api.PagedNoteResponse
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper
import java.time.Duration
import java.util.UUID

@Service
class NoteListCache(
  private val redis: StringRedisTemplate,
  private val mapper: ObjectMapper,
) {
  private fun key(userId: UUID) = "notes:list:$userId:default"

  fun get(userId: UUID): PagedNoteResponse? {
    val json = redis.opsForValue().get(key(userId)) ?: return null
    return mapper.readValue(json, PagedNoteResponse::class.java)
  }

  fun put(userId: UUID, response: PagedNoteResponse) {
    redis.opsForValue().set(key(userId), mapper.writeValueAsString(response), Duration.ofSeconds(60))
  }

  fun evict(userId: UUID) {
    redis.delete(key(userId))
  }
}