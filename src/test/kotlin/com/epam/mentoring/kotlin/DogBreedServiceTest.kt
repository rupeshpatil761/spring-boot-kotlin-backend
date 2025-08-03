package com.epam.mentoring.kotlin

import com.epam.mentoring.kotlin.client.DogBreedWebClient
import com.epam.mentoring.kotlin.dao.DogBreedRepository
import com.epam.mentoring.kotlin.model.DogBreed
import com.epam.mentoring.kotlin.service.DogBreedService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify

class DogBreedServiceTest {

    private val dogBreedRepository = mock(DogBreedRepository::class.java)
    private val dogBreedWebClient = mock(DogBreedWebClient::class.java)
    private val dogBreedService = DogBreedService(dogBreedRepository, dogBreedWebClient)


    @Test
    fun `test getBreeds returns all breeds`() = runBlocking {
        val expectedBreeds = listOf(
            DogBreed(1L, "bakharwal", "indian"),
            DogBreed(2L, "buhund", "norwegian")
        )
       `when`(dogBreedRepository.findAll()).thenReturn(expectedBreeds.asFlow())
        val result : Flow<DogBreed> = dogBreedService.getBreeds()
        val breeds = result.toList()
        assertNotNull(breeds)
        assertEquals(expectedBreeds.size, breeds.size)
        assertEquals(expectedBreeds[0].breed, breeds[0].breed)
        assertEquals(expectedBreeds[1].breed, breeds[1].breed)
    }

    @Test
    fun `test clearAll deletes all breeds from repository`() = runBlocking {
        `when`(dogBreedRepository.deleteAll()).thenReturn(Unit)
        dogBreedService.clearAll()
        verify(dogBreedRepository).deleteAll()
    }

    @Test
    fun `test getDogImage returns image from repository if exists`(): Unit = runBlocking {
        val imageBytes = "test image bytes".toByteArray()
        val existingDogBreed = DogBreed(breed = "husky", subBreed = "siberian", image = imageBytes)
        `when`(dogBreedRepository.findByBreed("husky")).thenReturn(existingDogBreed)
        val result = dogBreedService.getDogImage("husky")
        assertEquals(imageBytes, result)
        verify(dogBreedWebClient, org.mockito.Mockito.never()).getDogImage("husky")
    }

    @Test
    fun `test getDogImage fetches and stores image if not in repository`(): Unit = runBlocking {
        val imageBytes = "test image bytes".toByteArray()
        val existingDogBreed = DogBreed(breed = "husky", subBreed = "siberian")

        `when`(dogBreedRepository.findByBreed("husky")).thenReturn(existingDogBreed)
        `when`(dogBreedWebClient.getDogImage("husky")).thenReturn(imageBytes)
        `when`(dogBreedRepository.save(any())).thenReturn(existingDogBreed.copy(image = imageBytes))

        val result = dogBreedService.getDogImage("husky")

        assertEquals(imageBytes, result)
        verify(dogBreedWebClient).getDogImage("husky")
        verify(dogBreedRepository).save(any())
    }
}