package com.isas.desperadobe.auth.domain

import java.util.UUID

data class AuthenticatedUser(
  val id: UUID,
  val email: String,
)