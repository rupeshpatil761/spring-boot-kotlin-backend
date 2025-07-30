package com.epam.mentoring.kotlin.controller

import com.epam.mentoring.kotlin.dto.DogBreedResponse
import com.epam.mentoring.kotlin.exception.InvalidRequestException
import com.epam.mentoring.kotlin.service.DogBreedService
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Dog Breed APIs", description = "Breed APIs for demo purpose")
@RestController
@RequestMapping("v1/breeds")
class DogBreedController(private val dogBreedService: DogBreedService) {

    private val logger = LoggerFactory.getLogger(DogBreedController::class.java)

    @GetMapping
    suspend fun getAllDogBreeds(): Flow<DogBreedResponse> {
        logger.info("Getting all dog breads")
        return dogBreedService.getBreeds().map { dogBreed ->
            DogBreedResponse(
                breed = dogBreed.breed,
                subBreeds = dogBreed.subBreed?.split(",")?.filter { it.isNotBlank() }
            )
        }
    }

    @GetMapping("/sub-breeds")
    suspend fun getAllSubBreeds(): List<String> {
        logger.info("Getting all dog sub-breads")
        return dogBreedService.getBreeds().toList()
            .flatMap { breed ->
                breed.subBreed?.split(",")?.filter { it.isNotBlank() } ?: listOf()
            }
            .toList();
    }

    @GetMapping("/no-sub-breeds")
    suspend fun getBreedsWithoutSubBreeds() : List<String> {
        logger.info("Getting all dog breeds with no sub-breads")
        return dogBreedService.getBreeds()
            .toList()
            .filter { it.subBreed == null }
            .map { it.breed }
    }

    @GetMapping("/{breed}/sub-breeds")
    suspend fun getAllSubBreedsOfBreed(@PathVariable breed: String): List<String> {
        logger.info("Getting all sub breads of bread: $breed")
        if(breed.contains("@"))
            throw InvalidRequestException("Invalid breed: $breed")
        return dogBreedService.getBreeds().toList()
            .firstOrNull {it.breed.equals(breed, ignoreCase = true)}
            ?.subBreed?.split(",")
            ?.filter { it.isNotBlank() }
            ?: emptyList()
    }

    @GetMapping("/{breed}/image", produces = [MediaType.IMAGE_JPEG_VALUE])
    suspend fun getDogImage(@PathVariable breed: String): ByteArray {
        logger.info("Getting dog image of bread: $breed")
        return dogBreedService.getDogImage(breed)
    }
}