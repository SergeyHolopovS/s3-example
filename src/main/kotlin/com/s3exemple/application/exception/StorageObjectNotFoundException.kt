package com.s3exemple.application.exception

import java.util.UUID

class StorageObjectNotFoundException(id: UUID) :
    RuntimeException("Storage object '$id' was not found")
