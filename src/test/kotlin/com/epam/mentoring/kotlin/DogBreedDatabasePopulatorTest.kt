package com.epam.mentoring.kotlin

import com.epam.mentoring.kotlin.client.DogBreedWebClient
import com.epam.mentoring.kotlin.dao.DogBreedDatabasePopulator
import com.epam.mentoring.kotlin.model.DogBreed
import com.epam.mentoring.kotlin.service.DogBreedService
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.springframework.cache.CacheManager

class DogBreedDatabasePopulatorTest {

    private val dogBreedApiClient = mock(DogBreedWebClient::class.java)
    private val dogBreedService = mock(DogBreedService::class.java)
    private val cacheManager = mock(CacheManager::class.java)
    private val dogBreedDatabasePopulator = DogBreedDatabasePopulator(dogBreedApiClient, dogBreedService, cacheManager)

    @Test
    fun `test initializeDatabase populates empty database`() = runBlocking {
        val breeds = mapOf(
            "husky" to listOf("siberian"),
            "retriever" to listOf("golden")
        )
        `when`(dogBreedService.getBreeds()).thenReturn(flowOf())
        `when`(dogBreedApiClient.getBreeds()).thenReturn(breeds)

        dogBreedDatabasePopulator.initializeDatabase()
        verify(dogBreedService).save(breeds)
    }

    @Test
    fun `test initializeDatabase skips population for non-empty database`() = runBlocking {
        val existingBreed = DogBreed(1L, "husky", "siberian")
        `when`(dogBreedService.getBreeds()).thenReturn(flowOf(existingBreed))

        dogBreedDatabasePopulator.initializeDatabase()

        val breed = mapOf(existingBreed.breed to listOf(existingBreed.subBreed!!))
        verify(dogBreedService, never()).save(breed)
    }

}