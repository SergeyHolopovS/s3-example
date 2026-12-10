package com.s3exemple.application.usecase.storage.download

import com.s3exemple.application.usecase.storage.get.GetStorageObjectCommand
import com.s3exemple.application.usecase.storage.get.GetStorageObjectUseCase
import com.s3exemple.domain.storage.FileStorage
import org.springframework.stereotype.Service

/**
 * Находит метаданные объекта и открывает поток его содержимого для скачивания.
 * Закрытие возвращённого потока является ответственностью вызывающей стороны.
 */
@Service
class DownloadStorageObjectUseCase(
    private val getStorageObject: GetStorageObjectUseCase,
    private val fileStorage: FileStorage,
) {
    fun execute(command: DownloadStorageObjectCommand): DownloadStorageObjectResult {
        val metadata = getStorageObject.execute(GetStorageObjectCommand(command.id)).storageObject
        return DownloadStorageObjectResult(metadata, fileStorage.download(metadata.key))
    }
}
