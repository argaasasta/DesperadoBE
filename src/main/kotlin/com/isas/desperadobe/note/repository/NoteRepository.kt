package com.isas.desperadobe.note.repository

import com.isas.desperadobe.note.domain.Note
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface NoteRepository : JpaRepository<Note, UUID>