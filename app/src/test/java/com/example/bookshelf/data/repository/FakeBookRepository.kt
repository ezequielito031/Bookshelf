package com.example.bookshelf.data.repository

import com.example.bookshelf.data.local.BookEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.io.IOException

class FakeBookRepository : BookRepository {

    private val savedBooks =
        MutableStateFlow<List<BookEntity>>(emptyList())

    var searchResults: List<BookEntity> = emptyList()

    var shouldReturnError = false

    var searchDelay = 0L

    override fun getAllBooks(): Flow<List<BookEntity>> {
        return savedBooks
    }

    override suspend fun searchBooks(
        query: String
    ): List<BookEntity> {

        delay(searchDelay)

        if (shouldReturnError) {
            throw IOException("Network connection failed")
        }

        return searchResults
    }

    override suspend fun insertBook(book: BookEntity) {

        savedBooks.update { books ->

            if (books.any { it.id == book.id }) {
                books
            } else {
                books + book
            }
        }
    }

    override suspend fun updateBook(book: BookEntity) {

        savedBooks.update { books ->

            books.map {
                if (it.id == book.id) book else it
            }
        }
    }

    override suspend fun deleteBook(book: BookEntity) {

        savedBooks.update { books ->

            books.filterNot {
                it.id == book.id
            }
        }
    }
}