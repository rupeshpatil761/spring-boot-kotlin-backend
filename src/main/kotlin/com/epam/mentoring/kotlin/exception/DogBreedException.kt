package com.epam.mentoring.kotlin.exception

open class DogBreedException(override val message: String) : RuntimeException()

class InvalidRequestException(message: String) : DogBreedException("Invalid request: $message")

class BreedNotFoundException(breed: String) : DogBreedException("Breed not found: $breed")

class ExternalApiException(message: String) : DogBreedException("External API error: $message")