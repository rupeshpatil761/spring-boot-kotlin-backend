package com.epam.mentoring.kotlin.client

import com.epam.mentoring.kotlin.dto.DogBreedApiResponse
import com.epam.mentoring.kotlin.dto.DogImageResponse
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody

@Component
class DogBreedWebClient(private val webClient: WebClient) {
    companion object {
        const val DOG_BREED_API_URL = "https://dog.ceo/api/breeds/list/all"
    }

    suspend fun getBreeds(): Map<String, List<String>> {
        val response = webClient.get()
            .uri(DOG_BREED_API_URL)
            .retrieve()
            .awaitBody<DogBreedApiResponse>()
        return response.message
    }

    suspend fun getDogImage(breed: String): ByteArray {
        val imageResponse = webClient.get()
            .uri("https://dog.ceo/api/breed/$breed/images")
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .awaitBody<DogImageResponse>()

        val imageUrl = imageResponse.message.firstOrNull()
            ?: throw IllegalStateException("No images found for breed: $breed")

        return webClient.get()
            .uri(imageUrl)
            .accept(MediaType.IMAGE_JPEG)
            .retrieve()
            .awaitBody()
    }
}