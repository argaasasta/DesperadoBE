package com.isas.desperadobe.note.api

import org.springframework.data.domain.Page

data class PagedNoteResponse(
  val content: List<NoteResponse>,
  val page: Int,          // halaman saat ini (0-based)
  val size: Int,          // jumlah per halaman
  val totalElements: Long,
  val totalPages: Int,
) {
  companion object {
    fun from(page: Page<NoteResponse>) = PagedNoteResponse(
      content = page.content,
      page = page.number,
      size = page.size,
      totalElements = page.totalElements,
      totalPages = page.totalPages,
    )
  }
}