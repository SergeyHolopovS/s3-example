package com.s3exemple.application.usecase.storage.get

import com.s3exemple.application.exception.StorageObjectNotFoundException
import com.s3exemple.domain.`object`.StorageObjectRepository
import org.springframework.stereotype.Service

/** Возвращает метаданные объекта или сообщает, что объект не найден. */
@Service
class GetStorageObjectUseCase(
    private val repository: StorageObjectRepository,
) {
    fun execute(command: GetStorageObjectCommand): GetStorageObjectResult =
        GetStorageObjectResult(
            repository.findById(command.id)
                ?: throw StorageObjectNotFoundException(command.id)
        )
}
