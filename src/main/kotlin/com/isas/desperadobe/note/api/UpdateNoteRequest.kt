package com.isas.desperadobe.note.api

import jakarta.validation.constraints.NotBlank

data class UpdateNoteRequest(
  @field:NotBlank(message = "title tidak boleh kosong")
  val title: String,
  val content: String? = null,
)