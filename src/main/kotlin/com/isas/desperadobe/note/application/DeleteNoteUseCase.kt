package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.repository.NoteRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class DeleteNoteUseCase(
  private val noteRepository: NoteRepository,
) {
  @Transactional
  fun execute(id: UUID): Boolean {
    if (!noteRepository.existsById(id)) return false
    noteRepository.deleteById(id)
    return true
  }
}