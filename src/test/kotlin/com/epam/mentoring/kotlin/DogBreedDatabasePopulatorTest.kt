package com.epam.mentoring.kotlin

import com.epam.mentoring.kotlin.client.DogBreedWebClient
import com.epam.mentoring.kotlin.dao.DogBreedDatabasePopulator
import com.epam.mentoring.kotlin.service.DogBreedService
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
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

}