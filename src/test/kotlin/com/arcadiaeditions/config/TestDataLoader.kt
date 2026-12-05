package com.arcadiaeditions.config

import tools.jackson.core.JacksonException
import tools.jackson.databind.json.JsonMapper
import java.io.File
import java.nio.file.Files

class TestDataLoader(private val jpaManagedTypes: List<Class<*>>) {

    private val objectMapper = JsonMapper.builder().build()

    fun <T> loadCollectionTestDataAsObjects(collectionClass: Class<T>): List<T> {
        val jsonList = loadCollectionTestDataAsJson(collectionClass)
        return jsonList.map { json -> read(collectionClass, json) }
    }

    fun loadCollectionTestDataAsJson(collectionClass: Class<*>): List<String> {
        return readDirectoryFilesAsString("src/test/resources/data/jpa/${collectionClass.getSimpleName()}")
    }

    protected fun readDirectoryFilesAsString(directory: String): List<String> {
        return File(directory).listFiles()?.map { f ->
            try {
                Files.readString(f.toPath())
            } catch (e: java.io.IOException) {
                throw RuntimeException(e)
            }
        } ?: emptyList()
    }

    fun <T> read(type: Class<T>, json: String): T {
        try {
            return objectMapper.readValue(json, type)
        } catch (e: JacksonException) {
            throw RuntimeException("Error reading json test data for ${type.name}", e)
        }
    }
}
