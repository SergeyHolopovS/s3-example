package com.s3exemple.application.usecase.storage.download

import com.s3exemple.domain.`object`.StorageObject
import java.io.InputStream

data class DownloadStorageObjectResult(
    val metadata: StorageObject,
    val content: InputStream,
)
