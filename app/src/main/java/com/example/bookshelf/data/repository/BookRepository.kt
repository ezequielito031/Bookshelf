package com.example.bookshelf.data.repository

import com.example.bookshelf.data.local.BookEntity
import kotlinx.coroutines.flow.Flow

interface BookRepository {

    fun getAllBooks(): Flow<List<BookEntity>>

    suspend fun searchBooks(query: String): List<BookEntity>

    suspend fun insertBook(book: BookEntity)

    suspend fun updateBook(book: BookEntity)

    suspend fun deleteBook(book: BookEntity)
}