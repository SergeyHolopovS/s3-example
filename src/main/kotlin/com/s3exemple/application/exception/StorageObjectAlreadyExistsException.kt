package com.s3exemple.application.exception

class StorageObjectAlreadyExistsException(key: String) :
    RuntimeException("Storage object with key '$key' already exists")
