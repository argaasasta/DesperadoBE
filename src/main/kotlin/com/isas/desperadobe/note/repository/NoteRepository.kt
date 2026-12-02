package com.isas.desperadobe.note.repository

import com.isas.desperadobe.note.domain.Note
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface NoteRepository : JpaRepository<Note, UUID> {
  fun findByIdAndUser_Id(id: UUID, userId: UUID): Optional<Note>
  fun findAllByUser_IdOrderByCreatedAtDesc(userId: UUID): List<Note>
}