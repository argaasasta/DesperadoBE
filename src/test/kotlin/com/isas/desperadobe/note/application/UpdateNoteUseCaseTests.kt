package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.Note
import com.isas.desperadobe.note.domain.NoteNotFoundException
import com.isas.desperadobe.note.repository.NoteRepository
import com.isas.desperadobe.user.domain.User
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.util.Optional
import java.util.UUID

class UpdateNoteUseCaseTests {

  private val noteRepository = mockk<NoteRepository>()
  private val updateNoteUseCase = UpdateNoteUseCase(noteRepository)

  private fun dummyUser() = User(email = "a@b.com", name = "A", passwordHash = "HASH")

  @Test
  fun `melempar NoteNotFoundException kalau id tidak ada atau bukan milik user`() {
    val id = UUID.randomUUID()
    val userId = UUID.randomUUID()
    every { noteRepository.findByIdAndUser_Id(id, userId) } returns Optional.empty()

    assertThatThrownBy { updateNoteUseCase.execute(id, "x", null, userId) }
      .isInstanceOf(NoteNotFoundException::class.java)
  }

  @Test
  fun `mengubah title dan content kalau note ditemukan`() {
    val id = UUID.randomUUID()
    val userId = UUID.randomUUID()
    val existing = Note(title = "judul lama", user = dummyUser(), content = "konten lama")
      .apply { this.id = id }
    every { noteRepository.findByIdAndUser_Id(id, userId) } returns Optional.of(existing)

    val result = updateNoteUseCase.execute(id, "judul baru", "konten baru", userId)

    assertThat(result.title).isEqualTo("judul baru")
    assertThat(result.content).isEqualTo("konten baru")
  }

}