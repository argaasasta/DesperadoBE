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
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration::class)
class NoteUserRelationTests @Autowired constructor(
  private val noteRepository: NoteRepository,
  private val userRepository: UserRepository,
) {

  @Test
  fun `note tersimpan bersama pemiliknya`() {
    val user = userRepository.saveAndFlush(
      User(email = "arga@example.com", name = "Arga", passwordHash = "hash"),
    )

    val saved = noteRepository.saveAndFlush(
      Note(title = "Catatan Arga", user = user, content = "halo"),
    )

    val found = noteRepository.findById(saved.id!!)
    assertThat(found).isPresent
    assertThat(found.get().user.email).isEqualTo("arga@example.com")
    assertThat(found.get().user.name).isEqualTo("Arga")
  }

  @Test
  fun `daftar note hanya berisi note milik user itu`() {
    val arga = userRepository.saveAndFlush(
      User(email = "arga@example.com", name = "Arga", passwordHash = "hash"),
    )
    val budi = userRepository.saveAndFlush(
      User(email = "budi@example.com", name = "Budi", passwordHash = "hash"),
    )
    noteRepository.saveAndFlush(Note(title = "milik arga", user = arga))
    noteRepository.saveAndFlush(Note(title = "milik budi", user = budi))

    val result = noteRepository.findAllByUser_Id(arga.id!!, PageRequest.of(
      0,
      10,           // batas: min 1, max 100
      Sort.by(Sort.Direction.DESC, "createdAt"),
    ))

    assertThat(result).hasSize(1)

    assertThat(result.first().title).isEqualTo("milik arga")
  }
}