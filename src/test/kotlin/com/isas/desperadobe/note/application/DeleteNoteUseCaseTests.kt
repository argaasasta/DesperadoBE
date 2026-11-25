package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.NoteNotFoundException
import com.isas.desperadobe.note.repository.NoteRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.util.UUID

class DeleteNoteUseCaseTests {
  private val noteRepository = mockk<NoteRepository>()
  private val deleteNoteUseCase = DeleteNoteUseCase(noteRepository)

  @Test
  fun `mengembalikan false dan tidak menghapus kalau note tidak ada`() {
    val id = UUID.randomUUID()
    every { noteRepository.existsById(id) } returns false

    assertThatThrownBy { deleteNoteUseCase.execute(id) }
      .isInstanceOf(NoteNotFoundException::class.java)
    verify(exactly = 0) { noteRepository.deleteById(any()) }
  }

  @Test
  fun `menghapus dan mengembalikan true kalau note ada`() {
    val id = UUID.randomUUID()
    every { noteRepository.existsById(id) } returns true
    every { noteRepository.deleteById(id) } returns Unit

    deleteNoteUseCase.execute(id)
    verify(exactly = 1) { noteRepository.deleteById(id) }
  }
}