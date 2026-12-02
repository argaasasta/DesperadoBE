package com.isas.desperadobe.auth.domain

data class GoogleIdentity(
  val sub: String,     // id unik akun Google (stabil, walau email berubah)
  val email: String,
  val name: String,
)