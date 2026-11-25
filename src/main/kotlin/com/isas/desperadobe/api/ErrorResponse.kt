package com.isas.desperadobe.api

data class ErrorResponse(
  val status: Int,
  val error: String,
  val message: String,
  val fields: List<FieldError>? = null,
) {
  data class FieldError(val field: String, val message: String)
}
