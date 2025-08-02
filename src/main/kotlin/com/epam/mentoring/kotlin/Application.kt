package com.epam.mentoring.kotlin

import io.swagger.v3.oas.annotations.OpenAPIDefinition
import io.swagger.v3.oas.annotations.info.Info
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching
import org.springframework.context.annotation.Bean
import org.springframework.web.reactive.function.client.WebClient

@OpenAPIDefinition(
    info = Info(
        title = "Dog Breed Service",
        version = "1.0",
        description = "Template for Kotlin for Backend Developers mentoring programme"
    )
)
@EnableCaching
@SpringBootApplication
class Application {
    @Bean
    fun webClient(): WebClient = WebClient.create()
}

fun main(args: Array<String>) {
    runApplication<Application>(*args)
} 