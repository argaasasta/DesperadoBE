package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.NoteNotFoundException
import com.isas.desperadobe.note.repository.NoteRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class DeleteNoteUseCase(
  private val noteRepository: NoteRepository,
) {
  @Transactional
  fun execute(id: UUID): Boolean {
    if (!noteRepository.existsById(id)) throw NoteNotFoundException(id)
    noteRepository.deleteById(id)
    return true
  }
}