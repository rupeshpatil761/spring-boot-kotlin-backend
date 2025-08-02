package com.epam.mentoring.kotlin.model

import org.springframework.data.annotation.Id

data class DogBreed(
    @Id
    val id: Long? = null,
    val breed: String,
    val subBreed: String?,
    val image: ByteArray? = null
)
