package com.s3exemple.application.usecase.storage.delete

import com.s3exemple.application.exception.StorageObjectNotFoundException
import com.s3exemple.domain.`object`.StorageObjectRepository
import com.s3exemple.domain.storage.FileStorage
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/** Удаляет объект из файлового хранилища, а затем его метаданные из БД. */
@Service
class DeleteStorageObjectUseCase(
    private val repository: StorageObjectRepository,
    private val fileStorage: FileStorage,
) {
    @Transactional
    fun execute(command: DeleteStorageObjectCommand): DeleteStorageObjectResult {
        val storageObject = repository.findById(command.id)
            ?: throw StorageObjectNotFoundException(command.id)
        fileStorage.delete(storageObject.key)
        repository.deleteById(command.id)
        return DeleteStorageObjectResult(command.id)
    }
}
