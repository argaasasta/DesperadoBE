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
  private val event: NoteEventPublisher
) {
  fun execute(title: String, content: String?, userId: UUID): Note {
    val userRef = userRepository.getReferenceById(userId)
    val saved = noteRepository.saveAndFlush(Note(title = title, user = userRef, content = content))
    event.noteCreated(checkNotNull(saved.id))
    return saved
  }

}