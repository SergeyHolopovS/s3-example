package com.s3exemple.application.usecase.storage.upload

import com.s3exemple.application.exception.StorageObjectAlreadyExistsException
import com.s3exemple.domain.`object`.StorageObject
import com.s3exemple.domain.`object`.StorageObjectRepository
import com.s3exemple.domain.storage.FileStorage
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant
import java.util.UUID

/**
 * Загружает содержимое в файловое хранилище и сохраняет его метаданные.
 *
 * Если сохранить метаданные не удалось, уже загруженный объект удаляется,
 * чтобы в хранилище не оставался файл без соответствующей доменной записи.
 */
@Service
class UploadStorageObjectUseCase(
    private val fileStorage: FileStorage,
    private val repository: StorageObjectRepository,
    private val clock: Clock = Clock.systemUTC(),
) {
    fun execute(command: UploadStorageObjectCommand): UploadStorageObjectResult {
        require(command.key.isNotBlank()) { "Object key must not be blank" }
        require(command.fileName.isNotBlank()) { "File name must not be blank" }
        require(command.size >= 0) { "Object size must not be negative" }

        if (repository.existsByKey(command.key) || fileStorage.exists(command.key)) {
            throw StorageObjectAlreadyExistsException(command.key)
        }

        fileStorage.upload(
            key = command.key,
            inputStream = command.content,
            size = command.size,
            contentType = command.contentType,
        )

        val storageObject = try {
            repository.save(
                StorageObject(
                    id = UUID.randomUUID(),
                    key = command.key,
                    fileName = command.fileName,
                    contentType = command.contentType,
                    size = command.size,
                    createdAt = Instant.now(clock),
                )
            )
        } catch (exception: Exception) {
            fileStorage.delete(command.key)
            throw exception
        }

        return UploadStorageObjectResult(storageObject)
    }
}
