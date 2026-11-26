package com.isas.desperadobe.auth.api

import java.util.UUID

data class MeResponse(
  val id: UUID,
  val email: String,
)