package com.s3exemple.infrastructure.web

import com.s3exemple.application.exception.StorageObjectAlreadyExistsException
import com.s3exemple.application.exception.StorageObjectNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.HttpMediaTypeNotSupportedException
import java.time.Instant

data class ApiError(
    val status: Int,
    val error: String,
    val message: String,
    val timestamp: Instant = Instant.now(),
)

@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(StorageObjectNotFoundException::class)
    fun notFound(exception: StorageObjectNotFoundException) =
        error(HttpStatus.NOT_FOUND, exception.message.orEmpty())

    @ExceptionHandler(StorageObjectAlreadyExistsException::class)
    fun conflict(exception: StorageObjectAlreadyExistsException) =
        error(HttpStatus.CONFLICT, exception.message.orEmpty())

    @ExceptionHandler(IllegalArgumentException::class)
    fun badRequest(exception: IllegalArgumentException) =
        error(HttpStatus.BAD_REQUEST, exception.message.orEmpty())

    @ExceptionHandler(HttpMediaTypeNotSupportedException::class)
    fun unsupportedMediaType(exception: HttpMediaTypeNotSupportedException) =
        error(
            HttpStatus.UNSUPPORTED_MEDIA_TYPE,
            "Use multipart/form-data with the 'file' field or send an image directly with image/* Content-Type"
        )

    private fun error(status: HttpStatus, message: String): ResponseEntity<ApiError> =
        ResponseEntity.status(status).body(
            ApiError(status.value(), status.reasonPhrase, message)
        )
}
