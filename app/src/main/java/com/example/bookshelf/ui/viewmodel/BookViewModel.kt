package com.example.bookshelf.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.repository.BookRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookViewModel(
    private val repository: BookRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")

    val searchQuery: StateFlow<String> =
        _searchQuery.asStateFlow()

    private val _searchUiState =
        MutableStateFlow<SearchUiState>(SearchUiState.Idle)

    val searchUiState: StateFlow<SearchUiState> =
        _searchUiState.asStateFlow()

    val savedBooks: StateFlow<List<BookEntity>> =
        repository.getAllBooks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _libraryError =
        MutableStateFlow<String?>(null)

    val libraryError: StateFlow<String?> =
        _libraryError.asStateFlow()

    private var searchJob: Job? = null

    private var lastQuery = ""

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun searchBooks() {
        val query = _searchQuery.value.trim()

        if (query.isBlank()) {
            searchJob?.cancel()
            _searchUiState.value = SearchUiState.Idle
            return
        }

        executeSearch(query)
    }

    private fun executeSearch(query: String) {

        searchJob?.cancel()

        lastQuery = query

        searchJob = viewModelScope.launch {

            _searchUiState.value = SearchUiState.Loading

            try {

                val books = repository.searchBooks(query)

                _searchUiState.value =
                    SearchUiState.Success(books)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _searchUiState.value =
                    SearchUiState.Error(
                        "Unable to search books. Check your internet connection and try again."
                    )
            }
        }
    }

    fun retrySearch() {
        if (lastQuery.isNotBlank()) {
            executeSearch(lastQuery)
        }
    }

    fun addBook(book: BookEntity) {
        performLibraryAction {
            repository.insertBook(book)
        }
    }

    fun deleteBook(book: BookEntity) {
        performLibraryAction {
            repository.deleteBook(book)
        }
    }

    fun toggleReadStatus(book: BookEntity) {
        performLibraryAction {
            repository.updateBook(
                book.copy(
                    isCompleted = !book.isCompleted
                )
            )
        }
    }

    private fun performLibraryAction(
        action: suspend () -> Unit
    ) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _libraryError.value =
                    "Unable to update your library."
            }
        }
    }

    fun clearLibraryError() {
        _libraryError.value = null
    }
}