package com.epam.mentoring.kotlin

import com.epam.mentoring.kotlin.controller.DogBreedController
import com.epam.mentoring.kotlin.dto.DogBreedResponse
import com.epam.mentoring.kotlin.model.DogBreed
import com.epam.mentoring.kotlin.service.DogBreedService
import com.fasterxml.jackson.databind.ObjectMapper
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.mockito.kotlin.whenever
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.expectBodyList
import kotlin.collections.toList

class DogBreedControllerTest {

    private val dogBreedService = mock(DogBreedService::class.java)
    private val dogBreedController = DogBreedController(dogBreedService)
    private val webTestClient = WebTestClient.bindToController(dogBreedController).build()
    private val objectMapper = ObjectMapper()

    @Test
    fun `test getAllDogBreeds returns mapped responses`() = runBlocking {
        val dogBreeds = listOf(
            DogBreed(1L, "husky", "siberian"),
            DogBreed(2L, "retriever", "golden")
        )
        `when`(dogBreedService.getBreeds()).thenReturn(flowOf(*dogBreeds.toTypedArray()))

        val result = dogBreedController.getAllDogBreeds()

        val responses = result.toList()
        assertNotNull(responses)
        assertEquals(2, responses.size)
        assertEquals("husky", responses[0].breed)
        assertEquals(listOf("siberian"), responses[0].subBreeds)
        assertEquals("retriever", responses[1].breed)
        assertEquals(listOf("golden"), responses[1].subBreeds)
    }

    @Test
    fun `test getAllDogBreeds returns breeds with sub-breeds`() {
        val dogBreeds = flowOf(
            DogBreed(breed = "husky", subBreed = "siberian,alaskan")
        )
        whenever(dogBreedService.getBreeds()).thenReturn(dogBreeds)
        webTestClient.get()
            .uri("/v1/breeds")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBodyList<DogBreedResponse>()
            .hasSize(1)
            .contains(DogBreedResponse("husky", listOf("siberian", "alaskan")))
    }

    @Test
    fun `test getAllSubDogBreeds returns list of all sub-breeds`() {
        val dogBreeds = flowOf(
            DogBreed(breed = "husky", subBreed = "siberian,alaskan")
        )
        whenever(dogBreedService.getBreeds()).thenReturn(dogBreeds)
        val response = webTestClient.get()
            .uri("/v1/breeds/sub-breeds")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBody(String::class.java)
            .returnResult()
            .responseBody

        val subBreeds = objectMapper.readValue(response, Array<String>::class.java).toList()
        assertEquals(2, subBreeds.size)
        assertEquals(setOf("alaskan", "siberian"), subBreeds.toSet())
    }

    @Test
    fun `test getBreedsWithoutSubBreeds returns breeds with no sub-breeds`() {
        val dogBreeds = flowOf(
            DogBreed(breed = "husky", subBreed = "siberian,alaskan"),
            DogBreed(breed = "retriever", subBreed = "golden,labrador"),
            DogBreed(breed = "poodle", subBreed = null),
            DogBreed(breed = "beagle", subBreed = "")
        )

        whenever(dogBreedService.getBreeds()).thenReturn(dogBreeds)

        val response = webTestClient.get()
            .uri("/v1/breeds/no-sub-breeds")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBody(String::class.java)
            .returnResult()
            .responseBody

        val breeds = objectMapper.readValue(response, Array<String>::class.java).toList()
        assertEquals(setOf("poodle", "beagle"), breeds.toSet())
    }

    @Test
    fun `test getSubBreedsOfBreed returns sub-breeds for specified breed`() {
        val dogBreeds = flowOf(
            DogBreed(breed = "husky", subBreed = "siberian,alaskan"),
            DogBreed(breed = "retriever", subBreed = "golden,labrador"),
            DogBreed(breed = "poodle", subBreed = null)
        )

        whenever(dogBreedService.getBreeds()).thenReturn(dogBreeds)

        val response = webTestClient.get()
            .uri("/v1/breeds/husky/sub-breeds")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBody(String::class.java)
            .returnResult()
            .responseBody

        val subBreeds = objectMapper.readValue(response, Array<String>::class.java).toList()
        assertEquals(setOf("siberian", "alaskan"), subBreeds.toSet())
    }
}