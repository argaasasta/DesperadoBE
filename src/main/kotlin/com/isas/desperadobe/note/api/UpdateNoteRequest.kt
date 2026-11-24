package com.isas.desperadobe.note.api

data class UpdateNoteRequest(
  val title: String,
  val content: String? = null,
)