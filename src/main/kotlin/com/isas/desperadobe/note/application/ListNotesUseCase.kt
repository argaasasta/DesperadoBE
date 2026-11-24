package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.Note
import com.isas.desperadobe.note.repository.NoteRepository
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service

@Service
class ListNotesUseCase(
  private val noteRepository: NoteRepository,
) {
  fun execute(): List<Note> =
    noteRepository.findAll(Sort.by("createdAt").descending())
}