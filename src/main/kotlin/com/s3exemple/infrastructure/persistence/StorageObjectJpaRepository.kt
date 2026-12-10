package com.s3exemple.infrastructure.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface StorageObjectJpaRepository : JpaRepository<StorageObjectJpaEntity, UUID> {
    fun existsByKey(key: String): Boolean
}
