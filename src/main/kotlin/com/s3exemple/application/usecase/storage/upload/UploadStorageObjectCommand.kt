package com.s3exemple.application.usecase.storage.upload

import java.io.InputStream

data class UploadStorageObjectCommand(
    val key: String,
    val fileName: String,
    val contentType: String,
    val size: Long,
    val content: InputStream,
)
