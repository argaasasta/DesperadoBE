package com.isas.desperadobe.note.domain

import com.isas.desperadobe.user.domain.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.util.UUID
import java.time.Instant

@Entity
@Table(name = "notes")
class Note(
  @Column(nullable = false)
  var title: String,

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  var user: User,

  @Column(columnDefinition = "text")
  var content: String? = null,
) {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  var id: UUID? = null

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  var createdAt: Instant? = null

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  var updatedAt: Instant? = null
}