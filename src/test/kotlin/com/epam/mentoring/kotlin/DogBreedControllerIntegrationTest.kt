package com.epam.mentoring.kotlin

import com.epam.mentoring.kotlin.dto.DogBreedResponse
import com.epam.mentoring.kotlin.service.DogBreedService
import com.fasterxml.jackson.databind.ObjectMapper
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.cache.CacheManager
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.reactive.server.WebTestClient

@SpringBootTest
@AutoConfigureWebTestClient
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
/**
 * PER_METHOD lifecycle. This means that for every @Test method in your test class, JUnit will create a new instance of that class.
 * PER_CLASS lifecycle : creates only one instance of that test class for all of its test methods.
 */
class DogBreedControllerIntegrationTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @Autowired
    private lateinit var dogBreedService: DogBreedService

    @Autowired
    private lateinit var objectMapper : ObjectMapper

    @Autowired
    private lateinit var cacheManager: CacheManager

    @BeforeEach
    fun setup() {
        cacheManager.getCache("breeds")?.clear()
        runBlocking {
            dogBreedService.clearAll()
        }
    }

    @Test
    fun `test getAllDogBreeds returns all breeds with sub-breeds`() {
        val testBreeds = mapOf(
            "husky" to listOf("siberian", "alaskan"),
            "retriever" to listOf("golden", "labrador")
        )

        // save breeds for further testing
        runBlocking {
            dogBreedService.save(testBreeds)
        }

        val breeds = webTestClient.get()
            .uri("/v1/breeds")
            .exchange()
            .expectStatus().isOk
            .expectBodyList(DogBreedResponse::class.java)
            .returnResult()
            .responseBody!!

        assertEquals(2, breeds.size)
        assertTrue(breeds.contains(DogBreedResponse("husky", listOf("siberian", "alaskan"))))
        assertTrue(breeds.contains(DogBreedResponse("retriever", listOf("golden", "labrador"))))
    }

    @Test
    fun `test getAllDogBreeds returns all sub-breeds`() {
        val testBreeds = mapOf(
            "husky" to listOf("siberian", "alaskan"),
            "retriever" to listOf("golden", "labrador"),
            "poodle" to emptyList<String>()
        )

        // save breeds for further testing
        runBlocking {
            dogBreedService.save(testBreeds)
        }

        val subBreeds = webTestClient.get()
            .uri("/v1/breeds/sub-breeds")
            .exchange()
            .expectStatus().isOk
            .expectBodyList(List::class.java)
            .returnResult()
            .responseBody!!
            .first() as List<String>

        assertEquals(4, subBreeds.size)
        assertTrue(subBreeds.containsAll(listOf("siberian", "alaskan", "golden", "labrador")))
    }

    @Test
    fun `test getSubBreedsOfBreed returns sub-breeds for specific breed`() {
        val testBreeds = mapOf(
            "husky" to listOf("siberian", "alaskan"),
            "retriever" to listOf("golden", "labrador"),
            "bulldog" to listOf("english", "french"),
            "poodle" to emptyList<String>()
        )
        runBlocking {
            dogBreedService.save(testBreeds)
        }

        val subBreeds = webTestClient.get()
            .uri("/v1/breeds/husky/sub-breeds")
            .exchange()
            .expectStatus().isOk
            .expectBodyList(List::class.java)
            .returnResult()
            .responseBody!!
            .first() as List<String>

        assertEquals(2, subBreeds.size)
        assertTrue(subBreeds.containsAll(listOf("siberian", "alaskan")))
    }

}