package com.isas.desperadobe.user.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "users")
class User(
  @Column(nullable = false, unique = true)
  var email: String,

  @Column(nullable = false)
  var name: String,

  @Column(name = "password_hash")
  var passwordHash: String?,

  @Column(name = "google_sub", unique = true)
  var googleSub: String? = null,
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