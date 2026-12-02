package com.example.bookshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookshelf.ui.navigation.BookNavigation
import com.example.bookshelf.ui.theme.BookShelfTheme
import com.example.bookshelf.ui.viewmodel.BookViewModel
import com.example.bookshelf.ui.viewmodel.BookViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val repository =
            (application as BookShelfApplication)
                .container.bookRepository

        val factory =
            BookViewModelFactory(repository)

        setContent {

            BookShelfTheme {

                val bookViewModel: BookViewModel =
                    viewModel(factory = factory)

                BookNavigation(
                    viewModel = bookViewModel
                )
            }
        }
    }
}