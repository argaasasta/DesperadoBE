package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.repository.NoteRepository
import com.isas.desperadobe.user.domain.User
import com.isas.desperadobe.user.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.UUID

class CreateNoteUseCaseTests {
  private val noteRepository = mockk<NoteRepository>()
  private val userRepository = mockk<UserRepository>()
  val events = mockk<NoteEventPublisher>(relaxUnitFun = true)

  private val createNoteUseCase = CreateNoteUseCase(noteRepository, userRepository, events)

  private fun dummyUser() = User(email = "a@b.com", name = "A", passwordHash = "HASH")

  @Test
  fun `melampirkan user ke note baru`() {
    val userId = UUID.randomUUID()
    val noteId = UUID.randomUUID()
    val user = dummyUser()
    every { userRepository.getReferenceById(userId) } returns user
    every { noteRepository.saveAndFlush(any()) } answers {
      firstArg<com.isas.desperadobe.note.domain.Note>().apply { id = noteId }
    }

    val result = createNoteUseCase.execute("Judul", "Isi", userId)

    assertThat(result.title).isEqualTo("Judul")
    assertThat(result.content).isEqualTo("Isi")
    assertThat(result.user).isEqualTo(user)
    assertThat(result.id).isEqualTo(noteId)
    verify(exactly = 1) { events.noteCreated(noteId) }
  }

  @Test
  fun `content boleh null`() {
    val userId = UUID.randomUUID()
    val noteId = UUID.randomUUID()
    every { userRepository.getReferenceById(userId) } returns dummyUser()
    every { noteRepository.saveAndFlush(any()) } answers {
      firstArg<com.isas.desperadobe.note.domain.Note>().apply { id = noteId }
    }

    val result = createNoteUseCase.execute("Judul", null, userId)

    assertThat(result.content).isNull()
  }
}