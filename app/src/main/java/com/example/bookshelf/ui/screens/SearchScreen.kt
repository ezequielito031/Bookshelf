package com.example.bookshelf.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bookshelf.ui.components.BookCard
import com.example.bookshelf.ui.viewmodel.BookViewModel
import com.example.bookshelf.ui.viewmodel.SearchUiState

@Composable
fun SearchScreen(
    viewModel: BookViewModel,
    modifier: Modifier = Modifier
) {

    val query by viewModel.searchQuery
        .collectAsStateWithLifecycle()

    val uiState by viewModel.searchUiState
        .collectAsStateWithLifecycle()

    val savedBooks by viewModel.savedBooks
        .collectAsStateWithLifecycle()

    val libraryError by viewModel.libraryError
        .collectAsStateWithLifecycle()

    val savedIds = savedBooks.map { it.id }.toSet()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "BookShelf",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Discover your next favorite book",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            OutlinedTextField(
                value = query,
                onValueChange = viewModel::updateSearchQuery,
                label = {
                    Text("Search books or authors")
                },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = viewModel::searchBooks,
                enabled = query.isNotBlank()
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search books",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val state = uiState) {

            SearchUiState.Idle -> {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Search for a book to get started.")
                }
            }

            SearchUiState.Loading -> {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is SearchUiState.Success -> {

                if (state.books.isEmpty()) {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No books found.")
                    }

                } else {

                    Text(
                        text = "${state.books.size} results",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {

                        items(
                            items = state.books,
                            key = { it.id }
                        ) { book ->

                            BookCard(
                                book = book,
                                isSaved = book.id in savedIds,
                                onAddBook = {
                                    viewModel.addBook(book)
                                }
                            )
                        }
                    }
                }
            }

            is SearchUiState.Error -> {

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = viewModel::retrySearch
                    ) {
                        Text("Retry")
                    }
                }
            }
        }
    }

    libraryError?.let { message ->

        AlertDialog(
            onDismissRequest = viewModel::clearLibraryError,
            title = {
                Text("Library Error")
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(
                    onClick = viewModel::clearLibraryError
                ) {
                    Text("OK")
                }
            }
        )
    }
}