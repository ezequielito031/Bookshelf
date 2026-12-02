package com.example.bookshelf.ui.viewmodel

import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.repository.FakeBookRepository
import com.example.bookshelf.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BookViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeBookRepository

    private lateinit var viewModel: BookViewModel

    private val testBook = BookEntity(
        id = "book-1",
        title = "Harry Potter",
        author = "J. K. Rowling",
        coverUrl = null,
        isCompleted = false
    )

    @Before
    fun setup() {

        repository = FakeBookRepository()

        viewModel = BookViewModel(repository)
    }

    @Test
    fun initialStateIsIdle() {

        assertEquals(
            SearchUiState.Idle,
            viewModel.searchUiState.value
        )
    }

    @Test
    fun searchQueryUpdatesCorrectly() {

        viewModel.updateSearchQuery("Harry Potter")

        assertEquals(
            "Harry Potter",
            viewModel.searchQuery.value
        )
    }

    @Test
    fun searchDisplaysLoadingState() = runTest {

        repository.searchDelay = 1000L

        viewModel.updateSearchQuery("Harry Potter")
        viewModel.searchBooks()

        runCurrent()

        assertEquals(
            SearchUiState.Loading,
            viewModel.searchUiState.value
        )

        advanceUntilIdle()
    }

    @Test
    fun successfulSearchReturnsBooks() = runTest {

        repository.searchResults = listOf(testBook)

        viewModel.updateSearchQuery("Harry Potter")
        viewModel.searchBooks()

        advanceUntilIdle()

        assertEquals(
            SearchUiState.Success(listOf(testBook)),
            viewModel.searchUiState.value
        )
    }

    @Test
    fun failedSearchReturnsError() = runTest {

        repository.shouldReturnError = true

        viewModel.updateSearchQuery("Harry Potter")
        viewModel.searchBooks()

        advanceUntilIdle()

        assertTrue(
            viewModel.searchUiState.value
                    is SearchUiState.Error
        )
    }

    @Test
    fun retrySearchReturnsSuccess() = runTest {

        repository.shouldReturnError = true

        viewModel.updateSearchQuery("Harry Potter")
        viewModel.searchBooks()

        advanceUntilIdle()

        assertTrue(
            viewModel.searchUiState.value
                    is SearchUiState.Error
        )

        repository.shouldReturnError = false
        repository.searchResults = listOf(testBook)

        viewModel.retrySearch()

        advanceUntilIdle()

        assertEquals(
            SearchUiState.Success(listOf(testBook)),
            viewModel.searchUiState.value
        )
    }

    @Test
    fun emptySearchReturnsIdle() = runTest {

        viewModel.updateSearchQuery("")
        viewModel.searchBooks()

        advanceUntilIdle()

        assertEquals(
            SearchUiState.Idle,
            viewModel.searchUiState.value
        )
    }

    @Test
    fun addBookUpdatesLibrary() = runTest {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.savedBooks.collect {}
        }

        viewModel.addBook(testBook)

        advanceUntilIdle()

        assertEquals(
            listOf(testBook),
            viewModel.savedBooks.value
        )
    }

    @Test
    fun deleteBookUpdatesLibrary() = runTest {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.savedBooks.collect {}
        }

        viewModel.addBook(testBook)

        advanceUntilIdle()

        viewModel.deleteBook(testBook)

        advanceUntilIdle()

        assertTrue(
            viewModel.savedBooks.value.isEmpty()
        )
    }

    @Test
    fun toggleReadStatusUpdatesBook() = runTest {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.savedBooks.collect {}
        }

        viewModel.addBook(testBook)

        advanceUntilIdle()

        viewModel.toggleReadStatus(testBook)

        advanceUntilIdle()

        assertTrue(
            viewModel.savedBooks.value
                .first().isCompleted
        )
    }
}