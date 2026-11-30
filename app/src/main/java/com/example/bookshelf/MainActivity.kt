package com.example.bookshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookshelf.ui.screens.SearchScreen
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

        val factory = BookViewModelFactory(repository)

        setContent {

            BookShelfTheme {

                val bookViewModel: BookViewModel =
                    viewModel(factory = factory)

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    SearchScreen(
                        viewModel = bookViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}