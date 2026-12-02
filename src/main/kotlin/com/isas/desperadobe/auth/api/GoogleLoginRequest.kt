package com.isas.desperadobe.auth.api

import jakarta.validation.constraints.NotBlank

data class GoogleLoginRequest(
  @field:NotBlank(message = "idToken tidak boleh kosong")
  val idToken: String,
)