package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.Note
import com.isas.desperadobe.note.repository.NoteRepository
import com.isas.desperadobe.user.repository.UserRepository
import org.springframework.stereotype.Service
import java.util.*

@Service
class CreateNoteUseCase(
  private val noteRepository: NoteRepository,
  private val userRepository: UserRepository,
) {
  fun execute(title: String, content: String?, userId: UUID): Note {
    val userRef = userRepository.getReferenceById(userId)
    return noteRepository.saveAndFlush(Note(title = title, user = userRef, content = content))
  }

}