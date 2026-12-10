package com.s3exemple.infrastructure.storage

import com.s3exemple.domain.storage.FileStorage
import com.s3exemple.infrastructure.config.S3Properties
import org.springframework.stereotype.Service
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.HeadObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.model.S3Exception
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import java.io.InputStream
import java.time.Duration

@Service
class S3FileStorage(
    private val client: S3Client,
    private val presigner: S3Presigner,
    private val properties: S3Properties
) : FileStorage {

    override fun upload(
        key: String,
        inputStream: InputStream,
        size: Long,
        contentType: String
    ) : String {
        val request = PutObjectRequest.builder()
            .bucket(properties.bucket)
            .key(key)
            .contentType(contentType)
            .contentLength(size)
            .build()

        client.putObject(request, RequestBody.fromInputStream(inputStream, size))

        return key
    }

    override fun download(key: String): InputStream
        = client.getObject(
            GetObjectRequest.builder()
                .bucket(properties.bucket)
                .key(key)
                .build()
        )

    override fun delete(key: String) {
        client.deleteObject(
            DeleteObjectRequest.builder()
                .bucket(properties.bucket)
                .key(key)
                .build()
        )
    }

    override fun exists(key: String): Boolean {
        return try {
            client.headObject(
                HeadObjectRequest.builder()
                    .bucket(properties.bucket)
                    .key(key)
                    .build()
            )
            true
        } catch (exception: S3Exception) {
            if (exception.statusCode() == 404) return false
            else throw exception
        }
    }

    override fun getDownloadUrl(key: String, duration: Duration): String
        = presigner.presignGetObject {
            it.signatureDuration(duration)
                .getObjectRequest { request ->
                    request.bucket(properties.bucket)
                        .key(key)
                }
        }.url().toString()


}