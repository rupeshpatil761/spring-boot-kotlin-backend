package com.epam.mentoring.kotlin.config

import com.github.benmanes.caffeine.cache.Caffeine
import org.springframework.cache.caffeine.CaffeineCacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.concurrent.TimeUnit

@Configuration
class CacheConfig {

    @Bean
    fun caffeineCacheManager(): CaffeineCacheManager {
        val cacheManager = CaffeineCacheManager()

        // Enable async cache mode in the cache manager
        cacheManager.setAsyncCacheMode(true)

        // Configure Caffeine cache with custom settings
        cacheManager.setCaffeine(
            Caffeine.newBuilder()
                .expireAfterWrite(20, TimeUnit.MINUTES) // Entries expire after write (20 minutes)
                .maximumSize(100) // Maximum number of cache entries
        )

        return cacheManager
    }
}
