package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.Note
import com.isas.desperadobe.note.domain.NoteNotFoundException
import com.isas.desperadobe.note.repository.NoteRepository
import com.isas.desperadobe.user.domain.User
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.util.Optional
import java.util.UUID

class DeleteNoteUseCaseTests {
  private val noteRepository = mockk<NoteRepository>()
  private val deleteNoteUseCase = DeleteNoteUseCase(noteRepository)

  @Test
  fun `throw NoteNotFoundException dan tidak menghapus kalau note tidak ada atau bukan milik user`() {
    val id = UUID.randomUUID()
    val userId = UUID.randomUUID()
    every { noteRepository.findByIdAndUser_Id(id, userId) } returns Optional.empty()

    assertThatThrownBy { deleteNoteUseCase.execute(id, userId) }
      .isInstanceOf(NoteNotFoundException::class.java)
    verify(exactly = 0) { noteRepository.delete(any()) }
  }

  @Test
  fun `menghapus kalau note ada dan milik user`() {
    val id = UUID.randomUUID()
    val userId = UUID.randomUUID()
    val note = Note(
      title = "x",
      user = User(email = "a@b.com", name = "A", passwordHash = "HASH"),
    ).apply { this.id = id }
    every { noteRepository.findByIdAndUser_Id(id, userId) } returns Optional.of(note)
    every { noteRepository.delete(note) } returns Unit

    deleteNoteUseCase.execute(id, userId)

    verify(exactly = 1) { noteRepository.delete(note) }
  }
}