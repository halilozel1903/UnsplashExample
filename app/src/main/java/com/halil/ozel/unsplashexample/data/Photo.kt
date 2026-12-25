package com.halil.ozel.unsplashexample.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Photo(
    val id: String,
    val description: String? = null,
    @SerialName("alt_description") val altDescription: String? = null,
    val width: Int = 1,
    val height: Int = 1,
    val urls: Urls,
    val user: User,
    val links: Links,
) {
    @Serializable
    data class Urls(val small: String, val regular: String)

    @Serializable
    data class User(val name: String)

    @Serializable
    data class Links(val html: String)

    val title: String get() = description ?: altDescription ?: "Photo by ${user.name}"
}

@Serializable
data class SearchResult(val results: List<Photo>, @SerialName("total_pages") val totalPages: Int)
