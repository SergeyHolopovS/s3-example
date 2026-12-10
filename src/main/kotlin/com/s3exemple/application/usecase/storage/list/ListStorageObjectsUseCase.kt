package com.s3exemple.application.usecase.storage.list

import com.s3exemple.domain.`object`.StorageObjectRepository
import org.springframework.stereotype.Service

/** Возвращает список метаданных всех зарегистрированных объектов хранилища. */
@Service
class ListStorageObjectsUseCase(
    private val repository: StorageObjectRepository,
) {
    fun execute(command: ListStorageObjectsCommand): ListStorageObjectsResult =
        ListStorageObjectsResult(repository.findAll())
}
