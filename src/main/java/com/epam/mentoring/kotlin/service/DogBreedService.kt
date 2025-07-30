package com.epam.mentoring.kotlin.service

import com.epam.mentoring.kotlin.client.DogBreedWebClient
import com.epam.mentoring.kotlin.dao.DogBreedRepository
import com.epam.mentoring.kotlin.model.DogBreed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import org.slf4j.LoggerFactory
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service

@Service
class DogBreedService (private val dogBreedRepository: DogBreedRepository,
                       private val dogBreedWebClient: DogBreedWebClient) {
    private val logger = LoggerFactory.getLogger(DogBreedService::class.java)

    @Cacheable("breeds")
    fun getBreeds(): Flow<DogBreed> = dogBreedRepository.findAll()

    suspend fun save(breeds: Map<String, List<String>>) {
        val dogBreeds = breeds.map { (breed, subBreeds) ->
            DogBreed(
                breed = breed,
                subBreed = subBreeds.takeIf { it.isNotEmpty() }?.joinToString(",")
            )
        }
        dogBreedRepository.saveAll(dogBreeds).toList()
    }
}