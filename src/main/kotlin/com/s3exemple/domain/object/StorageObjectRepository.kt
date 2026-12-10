package com.s3exemple.domain.`object`

import java.util.UUID

interface StorageObjectRepository {
    fun save(storageObject: StorageObject): StorageObject
    fun findById(id: UUID): StorageObject?
    fun findAll(): List<StorageObject>
    fun existsByKey(key: String): Boolean
    fun deleteById(id: UUID)
}
