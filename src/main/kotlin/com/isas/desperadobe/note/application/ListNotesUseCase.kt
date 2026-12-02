package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.Note
import com.isas.desperadobe.note.repository.NoteRepository
import org.springframework.stereotype.Service
import java.util.*

@Service
class ListNotesUseCase(
  private val noteRepository: NoteRepository,
) {
  fun execute(userId: UUID): List<Note> =
    noteRepository.findAllByUser_IdOrderByCreatedAtDesc(userId)
}