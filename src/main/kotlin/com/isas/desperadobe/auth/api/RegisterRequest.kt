package com.isas.desperadobe.auth.api

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegisterRequest(
  @field:NotBlank(message = "email tidak boleh kosong")
  @field:Email(message = "format email tidak valid")
  val email: String,

  @field:NotBlank(message = "name tidak boleh kosong")
  val name: String,

  @field:NotBlank(message = "password tidak boleh kosong")
  @field:Size(min = 8, message = "password minimal 8 karakter")
  val password: String,
)