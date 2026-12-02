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
class NoteRepositoryTests @Autowired constructor(
  private val noteRepository: NoteRepository,
  private val userRepository: UserRepository,
) {

  @Test
  fun `should save and retrieve a note`() {
    val user = userRepository.saveAndFlush(
      User(email = "owner@example.com", name = "Owner", passwordHash = "hash"),
    )
    val saved = noteRepository.saveAndFlush(
      Note(title = "Belajar JPA", user = user, content = "Catatan pertama"),
    )

    assertThat(saved.id).isNotNull()
    assertThat(saved.createdAt).isNotNull()
    assertThat(saved.updatedAt).isNotNull()

    val found = noteRepository.findById(saved.id!!)
    assertThat(found).isPresent
    assertThat(found.get().title).isEqualTo("Belajar JPA")
    assertThat(found.get().content).isEqualTo("Catatan pertama")
  }
}