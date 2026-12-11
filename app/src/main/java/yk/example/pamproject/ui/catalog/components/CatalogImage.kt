package yk.example.pamproject.ui.catalog.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage

@Composable
internal fun FoodImagePlaceholder(
    category: String,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true,
) {
    Surface(
        modifier = modifier,
        color = if (category == "Minuman") {
            MaterialTheme.colorScheme.tertiaryContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(
                imageVector = if (category == "Minuman") Icons.Filled.LocalDrink else Icons.Filled.Restaurant,
                contentDescription = null,
                tint = if (category == "Minuman") {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
            )
            if (showLabel) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (category == "Minuman") {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                )
            }
        }
    }
}

@Composable
internal fun MenuImageThumbnail(
    imageUri: String?,
    category: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    if (imageUri.isNullOrBlank()) {
        FoodImagePlaceholder(category = category, modifier = modifier)
        return
    }
    SubcomposeAsyncImage(
        model = imageUri,
        contentDescription = "Foto menu",
        modifier = modifier,
        contentScale = contentScale,
        loading = {
            FoodImagePlaceholder(category = category, modifier = Modifier.fillMaxSize(), showLabel = false)
        },
        error = {
            FoodImagePlaceholder(category = category, modifier = Modifier.fillMaxSize())
        },
    )
}

@Composable
internal fun MenuImage(
    imageUri: String?,
    category: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    showLabel: Boolean = true,
) {
    if (imageUri.isNullOrBlank()) {
        FoodImagePlaceholder(category = category, modifier = modifier, showLabel = showLabel)
        return
    }
    SubcomposeAsyncImage(
        model = imageUri,
        contentDescription = "Foto menu",
        modifier = modifier,
        contentScale = contentScale,
        loading = {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                FoodImagePlaceholder(category = category, modifier = Modifier.fillMaxSize(), showLabel = false)
            }
        },
        error = {
            FoodImagePlaceholder(category = category, modifier = Modifier.fillMaxSize(), showLabel = showLabel)
        },
    )
}
