package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.Note
import com.isas.desperadobe.note.repository.NoteRepository
import com.isas.desperadobe.user.domain.User
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import java.util.UUID

class ListNotesUseCaseTests {

  private val noteRepository = mockk<NoteRepository>()
  private val useCase = ListNotesUseCase(noteRepository)

  @Test
  fun `mengembalikan halaman note sesuai pageable`() {
    val userId = UUID.randomUUID()
    val user = User(email = "a@b.com", name = "A", passwordHash = "HASH")
    val pageable = PageRequest.of(0, 2)
    val notes = listOf(
      Note(title = "1", user = user),
      Note(title = "2", user = user),
    )
    every { noteRepository.findAllByUser_Id(userId, pageable) } returns PageImpl(notes, pageable, 5)

    val result = useCase.execute(userId, pageable)

    assertThat(result.content).hasSize(2)
    assertThat(result.totalElements).isEqualTo(5)
    assertThat(result.totalPages).isEqualTo(3)
  }
}