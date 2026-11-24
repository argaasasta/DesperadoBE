package com.isas.desperadobe.note.api

data class CreateNoteRequest(
  val title: String,
  val content: String? = null,
)