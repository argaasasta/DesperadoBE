package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.repository.NoteRepository
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CreateNoteUseCaseTests {
  private val noteRepository = mockk<NoteRepository>()
  private val createNoteUseCase = CreateNoteUseCase(noteRepository)

  @Test
  fun `mengirim title dan content apa adanya ke repository`() {
    every { noteRepository.saveAndFlush(any()) } answers { firstArg() }

    val result = createNoteUseCase.execute("Judul", "Isi")

    assertThat(result.title).isEqualTo("Judul")
    assertThat(result.content).isEqualTo("Isi")
    assertThat(result.id).isNull()   // belum disimpan, jadi belum ada id
  }

  @Test
  fun `content boleh null`() {
    every { noteRepository.saveAndFlush(any()) } answers { firstArg() }

    val result = createNoteUseCase.execute("Judul", null)

    assertThat(result.content).isNull()
  }
}