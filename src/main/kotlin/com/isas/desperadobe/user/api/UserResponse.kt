package com.isas.desperadobe.user.api

import com.isas.desperadobe.user.domain.User
import java.time.Instant
import java.util.UUID

data class UserResponse(
  val id: UUID,
  val email: String,
  val name: String,
  val createdAt: Instant,
) {
  companion object {
    fun from(user: User) = UserResponse(
      id = user.id!!,
      email = user.email,
      name = user.name,
      createdAt = user.createdAt!!,
    )
  }
}