package com.s3exemple.infrastructure.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "storage_objects")
class StorageObjectJpaEntity(
    @Id
    var id: UUID = UUID.randomUUID(),

    @Column(name = "object_key", nullable = false, unique = true, updatable = false)
    var key: String = "",

    @Column(name = "file_name", nullable = false)
    var fileName: String = "",

    @Column(name = "content_type", nullable = false)
    var contentType: String = "application/octet-stream",

    @Column(nullable = false)
    var size: Long = 0,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.EPOCH,
)
