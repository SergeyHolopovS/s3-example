package com.s3exemple.application.usecase.storage.downloadurl

import java.time.Duration
import java.util.UUID

data class GetStorageObjectDownloadUrlCommand(
    val id: UUID,
    val duration: Duration = Duration.ofMinutes(15),
)
