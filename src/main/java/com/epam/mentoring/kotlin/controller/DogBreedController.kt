package com.epam.mentoring.kotlin.controller

import com.epam.mentoring.kotlin.dto.DogBreedResponse
import com.epam.mentoring.kotlin.service.DogBreedService
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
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
}