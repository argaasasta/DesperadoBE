package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.Note
import com.isas.desperadobe.note.repository.NoteRepository
import com.isas.desperadobe.user.domain.User
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import java.util.*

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

    val result = useCase.execute(userId, "", pageable)

    assertThat(result.content).hasSize(2)
    assertThat(result.totalElements).isEqualTo(5)
    assertThat(result.totalPages).isEqualTo(3)
  }

  @Test
  fun `keyword kosong  ambil semua tanpa filter`() {
    val userId = UUID.randomUUID()
    val pageable = PageRequest.of(0, 10)
    every { noteRepository.findAllByUser_Id(userId, pageable) } returns PageImpl(emptyList())

    useCase.execute(userId, null, pageable)

    verify { noteRepository.findAllByUser_Id(userId, pageable) }
    verify(exactly = 0) { noteRepository.searchByKeyword(any(), any(), any()) }
  }

  @Test
  fun `keyword terisi pakai searchByKeyword`() {
    val userId = UUID.randomUUID()
    val pageable = PageRequest.of(0, 10)
    every { noteRepository.searchByKeyword(userId, "jpa", pageable) } returns PageImpl(emptyList())

    useCase.execute(userId, "  jpa  ", pageable)

    // perhatikan: keyword di-trim sebelum dipakai
    verify { noteRepository.searchByKeyword(userId, "jpa", pageable) }
  }
}