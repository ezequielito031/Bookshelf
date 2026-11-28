package com.example.bookshelf.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookSearchResponse(
    val docs: List<BookDto> = emptyList()
)

@Serializable
data class BookDto(
    val key: String,
    val title: String,

    @SerialName("author_name")
    val authorNames: List<String> = emptyList(),

    @SerialName("cover_i")
    val coverId: Int? = null
) {
    val author: String
        get() = authorNames.joinToString(", ")
            .ifBlank { "Unknown Author" }

    val coverUrl: String?
        get() = coverId?.let {
            "https://covers.openlibrary.org/b/id/$it-M.jpg"
        }
}