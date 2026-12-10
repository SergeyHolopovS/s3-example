package com.s3exemple.domain.storage

import java.io.InputStream
import java.time.Duration

interface FileStorage  {

    fun upload(
        key: String,
        inputStream: InputStream,
        size: Long,
        contentType: String,
    ) : String

    fun download(key: String): InputStream

    fun delete(key: String)

    fun exists(key: String): Boolean

    fun getDownloadUrl(
        key: String,
        duration: Duration = Duration.ofMinutes(15),
    ): String

}