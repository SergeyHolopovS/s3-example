package com.s3exemple.infrastructure.persistence

import com.s3exemple.domain.`object`.StorageObject
import com.s3exemple.domain.`object`.StorageObjectRepository
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class JpaStorageObjectRepository(
    private val jpaRepository: StorageObjectJpaRepository,
) : StorageObjectRepository {

    override fun save(storageObject: StorageObject): StorageObject =
        jpaRepository.save(storageObject.toEntity()).toDomain()

    override fun findById(id: UUID): StorageObject? =
        jpaRepository.findById(id).orElse(null)?.toDomain()

    override fun findAll(): List<StorageObject> =
        jpaRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).map { it.toDomain() }

    override fun existsByKey(key: String): Boolean = jpaRepository.existsByKey(key)

    override fun deleteById(id: UUID) = jpaRepository.deleteById(id)

    private fun StorageObject.toEntity() = StorageObjectJpaEntity(
        id = id,
        key = key,
        fileName = fileName,
        contentType = contentType,
        size = size,
        createdAt = createdAt,
    )

    private fun StorageObjectJpaEntity.toDomain() = StorageObject(
        id = id,
        key = key,
        fileName = fileName,
        contentType = contentType,
        size = size,
        createdAt = createdAt,
    )
}
