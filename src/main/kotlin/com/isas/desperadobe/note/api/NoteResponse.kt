package com.isas.desperadobe.note.api

import com.isas.desperadobe.note.domain.Note
import java.time.Instant
import java.util.UUID

data class NoteResponse(
  val id: UUID,
  val title: String,
  val content: String?,
  val createdAt: Instant,
  val updatedAt: Instant,
) {
  companion object {
    fun from(note: Note) = NoteResponse(
      id = note.id!!,
      title = note.title,
      content = note.content,
      createdAt = note.createdAt!!,
      updatedAt = note.updatedAt!!,
    )
  }
}