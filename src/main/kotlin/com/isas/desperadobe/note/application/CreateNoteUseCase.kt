package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.Note
import com.isas.desperadobe.note.repository.NoteRepository
import org.springframework.stereotype.Service

@Service
class CreateNoteUseCase(
  private val noteRepository: NoteRepository,
) {
  fun execute(title: String, content: String?): Note =
    noteRepository.saveAndFlush(Note(title = title, content = content))
}