package com.isas.desperadobe.auth.api

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class LoginRequest(
  @field:NotBlank(message = "email tidak boleh kosong")
  @field:Email(message = "format email tidak valid")
  val email: String,
  @field:NotBlank(message = "password tidak boleh kosong")
  val password: String,
)