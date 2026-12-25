package com.halil.ozel.unsplashexample

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.halil.ozel.unsplashexample.data.Photo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotosScreen(state: PhotosState, onSearch: (String) -> Unit, onLoadMore: () -> Unit, onOpen: (Photo) -> Unit) {
    var text by rememberSaveable { mutableStateOf(state.query) }
    val focus = LocalFocusManager.current

    Scaffold(topBar = { TopAppBar(title = { Text("Unsplash") }) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Search photos") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions {
                    focus.clearFocus()
                    onSearch(text)
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Adaptive(160.dp),
                contentPadding = PaddingValues(16.dp),
                verticalItemSpacing = 8.dp,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(state.photos, key = Photo::id) { photo ->
                    AsyncImage(
                        model = photo.urls.small,
                        contentDescription = photo.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(photo.width.toFloat() / photo.height)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .clickable { onOpen(photo) },
                    )
                }
                item(span = StaggeredGridItemSpan.FullLine) { Footer(state, onLoadMore) }
            }
        }
    }
}

/** Is only on the screen at the end of the grid, so it asks for the next page. */
@Composable
private fun Footer(state: PhotosState, onLoadMore: () -> Unit) {
    when {
        state.error != null -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(state.error, style = MaterialTheme.typography.bodyLarge)
            Button(onClick = onLoadMore) { Text("Try again") }
        }

        state.hasMore -> {
            LaunchedEffect(state.query, state.photos.size) { onLoadMore() }
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }

        state.photos.isEmpty() -> Text("Nothing found for \"${state.query}\".")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoScreen(photo: Photo, onClose: () -> Unit) {
    val browser = LocalUriHandler.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Photo by ${photo.user.name}", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                actions = { TextButton(onClick = onClose) { Text("Close") } },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AsyncImage(
                model = photo.urls.regular,
                contentDescription = photo.title,
                modifier = Modifier.fillMaxWidth().aspectRatio(photo.width.toFloat() / photo.height),
            )
            Text(photo.title, Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodyLarge)
            // The guidelines of Unsplash ask for a link back to the photo.
            TextButton(
                onClick = { browser.openUri("${photo.links.html}?utm_source=unsplash_example&utm_medium=referral") },
                modifier = Modifier.padding(horizontal = 4.dp),
            ) { Text("See it on Unsplash") }
        }
    }
}
