package com.isas.desperadobe.note.application

import com.isas.desperadobe.note.domain.Note
import com.isas.desperadobe.note.domain.NoteNotFoundException
import com.isas.desperadobe.note.repository.NoteRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class UpdateNoteUseCase(
  private val noteRepository: NoteRepository,
) {
  /*
  Ini perbedaan besar JPA vs Room. Di Room, kamu wajib panggil`@Update` .
  Di JPA, entity yang kamu ambil via`findById` di dalam`@Transactional` itu statusnya managed — Hibernate
  mencatat perubahan field-nya, dan saat transaction commit, ia otomatis men-generate`UPDATE ... WHERE id = ?` . Jadi ubah field lalu return, cukup.
  Efek sampingnya:`@UpdateTimestamp` juga jalan, jadi`updated_at` ikut berubah otomatis. `created_at` harus tetap sama —
  itu poin verifikasi kamu di DBeaver. Kalau`created_at` ikut berubah, ada yang salah.
  Kalau`@Transactional` -nya dihapus, dirty checking mati dan update kamu hilang tanpa error. Jadi anotasi itu bukan dekorasi di sini.
   */
  @Transactional
  fun execute(id: UUID, title: String, content: String?, userId: UUID): Note {
    val note = noteRepository.findByIdAndUser_Id(id, userId).orElse(null)
      ?: throw NoteNotFoundException(id)

    note.title = title
    note.content = content

    return note
  }
}