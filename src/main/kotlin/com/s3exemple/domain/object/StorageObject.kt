package com.s3exemple.domain.`object`

import java.time.Instant
import java.util.UUID

data class StorageObject(
    val id: UUID,
    val key: String,
    val fileName: String,
    val contentType: String,
    val size: Long,
    val createdAt: Instant,
)
