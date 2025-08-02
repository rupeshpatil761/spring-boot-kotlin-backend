package com.epam.mentoring.kotlin.dao

import com.epam.mentoring.kotlin.client.DogBreedWebClient
import com.epam.mentoring.kotlin.service.DogBreedService
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.cache.CacheManager
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class DogBreedDatabasePopulator @Autowired constructor(
    val dogBreedApiClient: DogBreedWebClient,
    val dogBreedService: DogBreedService,
    val cacheManager: CacheManager
) {
    private val logger = LoggerFactory.getLogger(DogBreedDatabasePopulator::class.java)

    @EventListener(ApplicationReadyEvent::class)
    fun initializeDatabase() = runBlocking {
        logger.info("Starting database population")
        if (dogBreedService.getBreeds().firstOrNull() == null) {
            // TODO - If you create a bean from the cache instance, you could import it as a bean instead of the cache manager
            cacheManager.getCache("breeds")?.clear()
            logger.info("Database is empty, calling Breeds service")
            val breeds = dogBreedApiClient.getBreeds()
            logger.info("Saving ${breeds.size} breeds in the database")
            dogBreedService.save(breeds)
        }
    }
} 