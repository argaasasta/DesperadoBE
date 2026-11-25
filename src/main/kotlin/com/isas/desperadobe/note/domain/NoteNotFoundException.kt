package com.isas.desperadobe.note.domain

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.NOT_FOUND)
class NoteNotFoundException(id: java.util.UUID) :
  RuntimeException("Note dengan id $id tidak ditemukan")