package com.isas.desperadobe.note.repository

import com.isas.desperadobe.TestcontainersConfiguration
import com.isas.desperadobe.note.domain.Note
import com.isas.desperadobe.user.domain.User
import com.isas.desperadobe.user.repository.UserRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.context.annotation.Import

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration::class)
class NoteUserRelationTests @Autowired constructor(
  private val noteRepository: NoteRepository,
  private val userRepository: UserRepository,
) {

  @Test
  fun `note bisa disimpan tanpa user (user_id nullable)`() {
    val saved = noteRepository.saveAndFlush(Note(title = "Tanpa pemilik"))

    assertThat(saved.user).isNull()
  }

  @Test
  fun `note bisa dihubungkan ke user`() {
    val user = userRepository.saveAndFlush(
      User(email = "arga@example.com", name = "Arga", passwordHash = "bukan-hash-nyata"),
    )

    val note = Note(title = "Catatan Arga", content = "halo")
    note.user = user
    val saved = noteRepository.saveAndFlush(note)

    val found = noteRepository.findById(saved.id!!)
    assertThat(found).isPresent
    assertThat(found.get().user?.email).isEqualTo("arga@example.com")
    assertThat(found.get().user?.name).isEqualTo("Arga")
  }
}