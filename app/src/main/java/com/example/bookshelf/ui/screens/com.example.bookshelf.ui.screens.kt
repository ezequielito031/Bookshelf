package com.example.bookshelf.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.ui.components.LibraryBookCard
import com.example.bookshelf.ui.viewmodel.BookViewModel

@Composable
fun LibraryScreen(
    viewModel: BookViewModel,
    modifier: Modifier = Modifier
) {

    val savedBooks by viewModel.savedBooks
        .collectAsStateWithLifecycle()

    val libraryError by viewModel.libraryError
        .collectAsStateWithLifecycle()

    var bookToDelete by remember {
        mutableStateOf<BookEntity?>(null)
    }

    val completedBooks = savedBooks.count {
        it.isCompleted
    }

    val readingBooks = savedBooks.count {
        !it.isCompleted
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "My Library",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Manage your personal book collection",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement =
                    Arrangement.SpaceEvenly
            ) {

                LibraryStatistic(
                    label = "Total",
                    value = savedBooks.size
                )

                LibraryStatistic(
                    label = "Reading",
                    value = readingBooks
                )

                LibraryStatistic(
                    label = "Completed",
                    value = completedBooks
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (savedBooks.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Your library is empty",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Search for books and add them to your library."
                    )
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {

                items(
                    items = savedBooks,
                    key = { it.id }
                ) { book ->

                    LibraryBookCard(
                        book = book,
                        onToggleStatus = {
                            viewModel.toggleReadStatus(book)
                        },
                        onDeleteBook = {
                            bookToDelete = book
                        }
                    )
                }
            }
        }
    }

    bookToDelete?.let { book ->

        AlertDialog(
            onDismissRequest = {
                bookToDelete = null
            },
            title = {
                Text("Delete Book")
            },
            text = {
                Text(
                    "Remove ${book.title} from your library?"
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        viewModel.deleteBook(book)
                        bookToDelete = null
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        bookToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    libraryError?.let { message ->

        AlertDialog(
            onDismissRequest =
                viewModel::clearLibraryError,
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

@Composable
private fun LibraryStatistic(
    label: String,
    value: Int
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}