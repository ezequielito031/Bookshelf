package com.example.bookshelf.ui.components

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

@Composable
fun BookCover(
    coverUrl: String?,
    title: String
) {
    AsyncImage(
        model = coverUrl,
        contentDescription = "Cover of $title",
        placeholder = painterResource(
            R.drawable.ic_menu_gallery
        ),
        error = painterResource(
            R.drawable.ic_menu_report_image
        ),
        fallback = painterResource(
            R.drawable.ic_menu_gallery
        ),
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .width(85.dp)
            .height(125.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                MaterialTheme.colorScheme.surfaceVariant
            )
    )
}