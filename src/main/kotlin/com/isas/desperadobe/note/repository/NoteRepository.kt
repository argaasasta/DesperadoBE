package com.isas.desperadobe.note.repository

import com.isas.desperadobe.note.domain.Note
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.Optional
import java.util.UUID

interface NoteRepository : JpaRepository<Note, UUID> {
  fun findByIdAndUser_Id(id: UUID, userId: UUID): Optional<Note>
  fun findAllByUser_Id(userId: UUID, pageable: Pageable): Page<Note>
  @Query(
    """
    SELECT n FROM Note n
    WHERE n.user.id = :userId
      AND (
        LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
      )
    """,
  )
  fun searchByKeyword(
    @Param("userId") userId: UUID,
    @Param("keyword") keyword: String,
    pageable: Pageable,
  ): Page<Note>
}