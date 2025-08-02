package com.epam.mentoring.kotlin.dao

import com.epam.mentoring.kotlin.model.DogBreed
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface DogBreedRepository : CoroutineCrudRepository<DogBreed, Long> {
    suspend fun findByBreed(breed : String): DogBreed?
}