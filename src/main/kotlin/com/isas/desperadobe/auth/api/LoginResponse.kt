package com.isas.desperadobe.auth.api

data class LoginResponse(
  val accessToken: String,
  val tokenType: String = "Bearer",
)