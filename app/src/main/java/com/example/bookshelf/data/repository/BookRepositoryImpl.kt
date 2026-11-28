package com.example.bookshelf.data.repository

import com.example.bookshelf.data.local.BookDao
import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.remote.BookApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class BookRepositoryImpl(
    private val bookDao: BookDao,
    private val bookApiService: BookApiService
) : BookRepository {

    override fun getAllBooks(): Flow<List<BookEntity>> {
        return bookDao.getAllBooks()
    }

    override suspend fun searchBooks(
        query: String
    ): List<BookEntity> = withContext(Dispatchers.IO) {

        bookApiService.searchBooks(query).docs.map { book ->

            BookEntity(
                id = book.key,
                title = book.title,
                author = book.author,
                coverUrl = book.coverUrl,
                isCompleted = false
            )
        }.distinctBy { it.id }
    }

    override suspend fun insertBook(book: BookEntity) {
        withContext(Dispatchers.IO) {
            bookDao.insertBook(book)
        }
    }

    override suspend fun updateBook(book: BookEntity) {
        withContext(Dispatchers.IO) {
            bookDao.updateBook(book)
        }
    }

    override suspend fun deleteBook(book: BookEntity) {
        withContext(Dispatchers.IO) {
            bookDao.deleteBook(book)
        }
    }
}