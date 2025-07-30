package com.epam.mentoring.kotlin.exception

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import java.time.LocalDateTime

@ControllerAdvice
class GlobalErrorHandler {
    private val logger = LoggerFactory.getLogger(GlobalErrorHandler::class.java)

    @ExceptionHandler(DogBreedException::class)
    fun handleDogBreedException(ex: DogBreedException): ResponseEntity<ErrorResponse> {
        val status = when (ex) {
            is BreedNotFoundException -> HttpStatus.NOT_FOUND
            is ExternalApiException -> HttpStatus.SERVICE_UNAVAILABLE
            is InvalidRequestException -> HttpStatus.BAD_REQUEST
            else -> HttpStatus.INTERNAL_SERVER_ERROR
        }

        return ResponseEntity
            .status(status)
            .body(
                ErrorResponse(
                    timestamp = LocalDateTime.now(),
                    status = status.value(),
                    error = status.reasonPhrase,
                    message = ex.message ?: "An error occurred",
                    path = null
                )
            )
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ResponseEntity<ErrorResponse> {
        logger.error(ex.message, ex)

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(
                ErrorResponse(
                    timestamp = LocalDateTime.now(),
                    status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    error = HttpStatus.INTERNAL_SERVER_ERROR.reasonPhrase,
                    message = "An unexpected error occurred",
                    path = null
                )
            )
    }
} 