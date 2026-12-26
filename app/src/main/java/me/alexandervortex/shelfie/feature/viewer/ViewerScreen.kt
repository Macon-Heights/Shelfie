package me.alexandervortex.shelfie.feature.viewer

import android.widget.Toast
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import kotlinx.coroutines.flow.first
import me.alexandervortex.shelfie.app.navigation.SettingsRoute
import me.alexandervortex.shelfie.domain.model.ReadingPosition
import me.alexandervortex.shelfie.feature.viewer.mvi.ViewerIntent

@Composable
fun ViewerScreen(
    id: String,
    viewModel: ViewerViewModel,
    nav: NavController
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val listState = rememberLazyListState()

    val serviceState = state.serviceState
    val book = state.book

    LaunchedEffect(id) {
        viewModel.onIntent(ViewerIntent.LoadBook(id))
        viewModel.onIntent(ViewerIntent.BindService)
    }

    LaunchedEffect(book) {
        val loadedBook = book?.takeIf { it.id == id && it.elements.isNotEmpty() }
            ?: return@LaunchedEffect
        snapshotFlow { listState.layoutInfo.viewportSize.height }.first { it > 0 }
        val position = loadedBook.readingPosition.within(loadedBook.elements.size)
        listState.scrollToReadingPosition(position)
    }

    LaunchedEffect(state.error) {
        if (state.error.isNotBlank()) {
            Toast.makeText(context, state.error, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(serviceState.error) {
        if (serviceState.error.isNotBlank()) {
            Toast.makeText(context, serviceState.error, Toast.LENGTH_SHORT).show()
        }
    }

    val currentBookId by rememberUpdatedState(book?.id)
    val isPlaying by rememberUpdatedState(serviceState.isPlaying)
    DisposableEffect(lifecycleOwner, id) {
        val save = {
            if (currentBookId == id && !isPlaying) {
                listState.readingPosition()?.let { position ->
                    viewModel.onIntent(ViewerIntent.SaveReadingPosition(id, position))
                }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) save()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            save()
            viewModel.onIntent(ViewerIntent.UnbindService)
        }
    }

    LaunchedEffect(serviceState.position.index, serviceState.isPlaying, book?.id) {
        if (serviceState.isPlaying && book?.id == id &&
            serviceState.position.index in book.elements.indices
        ) {
            snapshotFlow { listState.layoutInfo.viewportSize.height }.first { it > 0 }
            listState.scrollToReadingPosition(
                ReadingPosition(serviceState.position.index),
                animated = true,
            )
        }
    }

    ViewerContent(
        state = state,
        listState = listState,
        onIntent = viewModel::onIntent,
        resolveLink = viewModel::resolveLink,
        onSettingsClick = { nav.navigate(SettingsRoute.route) }
    )
}