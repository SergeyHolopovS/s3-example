package com.s3exemple.infrastructure.web

import com.s3exemple.application.usecase.storage.delete.DeleteStorageObjectCommand
import com.s3exemple.application.usecase.storage.delete.DeleteStorageObjectUseCase
import com.s3exemple.application.usecase.storage.download.DownloadStorageObjectCommand
import com.s3exemple.application.usecase.storage.download.DownloadStorageObjectUseCase
import com.s3exemple.application.usecase.storage.downloadurl.GetStorageObjectDownloadUrlCommand
import com.s3exemple.application.usecase.storage.downloadurl.GetStorageObjectDownloadUrlUseCase
import com.s3exemple.application.usecase.storage.exists.StorageObjectExistsCommand
import com.s3exemple.application.usecase.storage.exists.StorageObjectExistsUseCase
import com.s3exemple.application.usecase.storage.get.GetStorageObjectCommand
import com.s3exemple.application.usecase.storage.get.GetStorageObjectUseCase
import com.s3exemple.application.usecase.storage.list.ListStorageObjectsCommand
import com.s3exemple.application.usecase.storage.list.ListStorageObjectsUseCase
import com.s3exemple.application.usecase.storage.upload.UploadStorageObjectCommand
import com.s3exemple.application.usecase.storage.upload.UploadStorageObjectUseCase
import com.s3exemple.domain.`object`.StorageObject
import org.springframework.core.io.InputStreamResource
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.net.URI
import java.time.Duration
import java.time.Instant
import java.util.UUID

data class StorageObjectResponse(
    val id: UUID,
    val key: String,
    val fileName: String,
    val contentType: String,
    val size: Long,
    val createdAt: Instant,
)

data class DownloadUrlResponse(val url: String)
data class StorageObjectExistsResponse(val exists: Boolean)

@RestController
@RequestMapping("/api/storage/objects")
class StorageObjectController(
    private val upload: UploadStorageObjectUseCase,
    private val get: GetStorageObjectUseCase,
    private val list: ListStorageObjectsUseCase,
    private val download: DownloadStorageObjectUseCase,
    private val exists: StorageObjectExistsUseCase,
    private val getDownloadUrl: GetStorageObjectDownloadUrlUseCase,
    private val delete: DeleteStorageObjectUseCase,
) {
    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun upload(
        @RequestParam file: MultipartFile,
        @RequestParam(required = false) key: String?,
    ): ResponseEntity<StorageObjectResponse> {
        val fileName = file.originalFilename ?: "file"
        return file.inputStream.use { content ->
            upload(
                content = content,
                size = file.size,
                contentType = file.contentType ?: MediaType.APPLICATION_OCTET_STREAM_VALUE,
                fileName = fileName,
                key = key,
            )
        }
    }

    /**
     * Принимает изображение непосредственно в теле запроса, например с
     * Content-Type: image/jpeg. Имя можно передать параметром fileName.
     */
    @PostMapping(
        consumes = ["image/*", MediaType.APPLICATION_OCTET_STREAM_VALUE]
    )
    fun uploadRaw(
        @RequestBody content: ByteArray,
        @RequestHeader(HttpHeaders.CONTENT_TYPE, required = false)
        contentType: String?,
        @RequestParam(required = false) fileName: String?,
        @RequestParam(required = false) key: String?,
    ): ResponseEntity<StorageObjectResponse> {
        require(content.isNotEmpty()) { "Uploaded file must not be empty" }

        val mediaType = contentType ?: MediaType.APPLICATION_OCTET_STREAM_VALUE
        val resolvedFileName = fileName?.takeIf { it.isNotBlank() }
            ?: defaultFileName(mediaType)

        return ByteArrayInputStream(content).use { input ->
            upload(
                content = input,
                size = content.size.toLong(),
                contentType = mediaType,
                fileName = resolvedFileName,
                key = key,
            )
        }
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: UUID): StorageObjectResponse =
        get.execute(GetStorageObjectCommand(id)).storageObject.toResponse()

    @GetMapping
    fun list(): List<StorageObjectResponse> =
        list.execute(ListStorageObjectsCommand).storageObjects.map { it.toResponse() }

    @GetMapping("/{id}/content")
    fun download(@PathVariable id: UUID): ResponseEntity<InputStreamResource> {
        val result = download.execute(DownloadStorageObjectCommand(id))
        val mediaType = runCatching { MediaType.parseMediaType(result.metadata.contentType) }
            .getOrDefault(MediaType.APPLICATION_OCTET_STREAM)

        return ResponseEntity.ok()
            .contentType(mediaType)
            .contentLength(result.metadata.size)
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(result.metadata.fileName).build().toString(),
            )
            .body(InputStreamResource(result.content))
    }

    @GetMapping("/{id}/exists")
    fun exists(@PathVariable id: UUID) = StorageObjectExistsResponse(
        exists.execute(StorageObjectExistsCommand(id)).exists
    )

    @GetMapping("/{id}/download-url")
    fun getDownloadUrl(
        @PathVariable id: UUID,
        @RequestParam(defaultValue = "900") ttlSeconds: Long,
    ) = DownloadUrlResponse(
        getDownloadUrl.execute(
            GetStorageObjectDownloadUrlCommand(id, Duration.ofSeconds(ttlSeconds))
        ).url
    )

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): ResponseEntity<Void> {
        delete.execute(DeleteStorageObjectCommand(id))
        return ResponseEntity.noContent().build()
    }

    private fun upload(
        content: InputStream,
        size: Long,
        contentType: String,
        fileName: String,
        key: String?,
    ): ResponseEntity<StorageObjectResponse> {
        val objectKey = key?.takeIf { it.isNotBlank() }
            ?: "${UUID.randomUUID()}/$fileName"
        val result = upload.execute(
            UploadStorageObjectCommand(
                key = objectKey,
                fileName = fileName,
                contentType = contentType,
                size = size,
                content = content,
            )
        ).storageObject

        return ResponseEntity.created(URI.create("/api/storage/objects/${result.id}"))
            .body(result.toResponse())
    }

    private fun defaultFileName(contentType: String): String {
        val subtype = runCatching { MediaType.parseMediaType(contentType).subtype }
            .getOrDefault("bin")
            .substringBefore('+')
        return "image.$subtype"
    }

    private fun StorageObject.toResponse() = StorageObjectResponse(
        id = id,
        key = key,
        fileName = fileName,
        contentType = contentType,
        size = size,
        createdAt = createdAt,
    )
}
