package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.repository.NoteRepository
import com.isas.desperadobe.user.domain.User
import com.isas.desperadobe.user.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.UUID

class CreateNoteUseCaseTests {
  private val noteRepository = mockk<NoteRepository>()
  private val userRepository = mockk<UserRepository>()
  private val createNoteUseCase = CreateNoteUseCase(noteRepository, userRepository)

  private fun dummyUser() = User(email = "a@b.com", name = "A", passwordHash = "HASH")

  @Test
  fun `melampirkan user ke note baru`() {
    val userId = UUID.randomUUID()
    val user = dummyUser()
    every { userRepository.getReferenceById(userId) } returns user
    every { noteRepository.saveAndFlush(any()) } answers { firstArg() }

    val result = createNoteUseCase.execute("Judul", "Isi", userId)

    assertThat(result.title).isEqualTo("Judul")
    assertThat(result.content).isEqualTo("Isi")
    assertThat(result.user).isEqualTo(user)
    assertThat(result.id).isNull()   // belum disimpan, jadi belum ada id
  }

  @Test
  fun `content boleh null`() {
    val userId = UUID.randomUUID()
    every { userRepository.getReferenceById(userId) } returns dummyUser()
    every { noteRepository.saveAndFlush(any()) } answers { firstArg() }

    val result = createNoteUseCase.execute("Judul", null, userId)

    assertThat(result.content).isNull()
  }
}