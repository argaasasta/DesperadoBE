package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.Note
import com.isas.desperadobe.note.repository.NoteRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import java.util.*

@Service
class ListNotesUseCase(
  private val noteRepository: NoteRepository,
) {
  fun execute(userId: UUID, keyword: String?, pageable: Pageable): Page<Note> =
    if (keyword.isNullOrBlank()) {
      noteRepository.findAllByUser_Id(userId, pageable)
    } else {
      noteRepository.searchByKeyword(userId, keyword.trim(), pageable)
    }
}