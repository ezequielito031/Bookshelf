package com.example.bookshelf.di

import android.content.Context
import com.example.bookshelf.data.local.BookDatabase
import com.example.bookshelf.data.remote.RetrofitInstance
import com.example.bookshelf.data.repository.BookRepository
import com.example.bookshelf.data.repository.BookRepositoryImpl

class AppContainer(context: Context) {

    private val applicationContext =
        context.applicationContext

    private val database by lazy {
        BookDatabase.getDatabase(applicationContext)
    }

    private val bookApiService by lazy {
        RetrofitInstance.api
    }

    val bookRepository: BookRepository by lazy {

        BookRepositoryImpl(
            bookDao = database.bookDao(),
            bookApiService = bookApiService
        )
    }
}