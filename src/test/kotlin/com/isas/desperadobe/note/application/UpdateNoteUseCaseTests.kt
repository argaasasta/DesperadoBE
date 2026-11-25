package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.Note
import com.isas.desperadobe.note.repository.NoteRepository
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.Optional
import java.util.UUID

class UpdateNoteUseCaseTests {

  private val noteRepository = mockk<NoteRepository>()
  private val updateNoteUseCase = UpdateNoteUseCase(noteRepository)

  @Test
  fun `mengembalikan null kalau note tidak ditemukan`() {
    val id = UUID.randomUUID()
    every { noteRepository.findById(id) } returns Optional.empty<Note>()

    val result = updateNoteUseCase.execute(id, "judul baru", null)

    assertThat(result).isNull()
  }

  @Test
  fun `mengubah title dan content kalau note ditemukan`() {
    val id = UUID.randomUUID()
    val existing = Note(title = "judul lama", content = "konten lama").apply { this.id = id }
    every { noteRepository.findById(id) } returns Optional.of(existing)

    val result = updateNoteUseCase.execute(id, "judul baru", "konten baru")

    assertThat(result).isNotNull()
    assertThat(result!!.title).isEqualTo("judul baru")
    assertThat(result.content).isEqualTo("konten baru")
  }

}