package com.s3exemple.application.usecase.storage.exists

import com.s3exemple.domain.`object`.StorageObjectRepository
import com.s3exemple.domain.storage.FileStorage
import org.springframework.stereotype.Service

/**
 * Проверяет, что объект зарегистрирован в БД и физически присутствует
 * в файловом хранилище.
 */
@Service
class StorageObjectExistsUseCase(
    private val repository: StorageObjectRepository,
    private val fileStorage: FileStorage,
) {
    fun execute(command: StorageObjectExistsCommand): StorageObjectExistsResult =
        StorageObjectExistsResult(
            repository.findById(command.id)
                ?.let { fileStorage.exists(it.key) }
                ?: false
        )
}
