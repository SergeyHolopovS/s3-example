package com.s3exemple.application.usecase.storage.downloadurl

import com.s3exemple.application.usecase.storage.get.GetStorageObjectCommand
import com.s3exemple.application.usecase.storage.get.GetStorageObjectUseCase
import com.s3exemple.domain.storage.FileStorage
import org.springframework.stereotype.Service

/** Создаёт ограниченную по времени ссылку на скачивание объекта. */
@Service
class GetStorageObjectDownloadUrlUseCase(
    private val getStorageObject: GetStorageObjectUseCase,
    private val fileStorage: FileStorage,
) {
    fun execute(command: GetStorageObjectDownloadUrlCommand): GetStorageObjectDownloadUrlResult {
        require(!command.duration.isNegative && !command.duration.isZero) {
            "URL lifetime must be positive"
        }
        val storageObject = getStorageObject.execute(
            GetStorageObjectCommand(command.id)
        ).storageObject
        return GetStorageObjectDownloadUrlResult(
            fileStorage.getDownloadUrl(storageObject.key, command.duration)
        )
    }
}
