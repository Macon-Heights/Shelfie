package me.alexandervortex.shelfie.feature.preview

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import me.alexandervortex.shelfie.R

@Composable
fun PreviewScreen(
    uri: Uri?,
    viewModel: PreviewScreenViewModel,
    navController: NavHostController,
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(uri) {
        viewModel.onIntent(PreviewScreenIntent.Add(uri))
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is PreviewScreenEffect.ShowToast ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_LONG).show()

                is PreviewScreenEffect.NavigateTo ->
                    navController.navigate(effect.route)

                is PreviewScreenEffect.Close ->
                    navController.navigateUp()
            }
        }
    }

    when (val current = state) {
        PreviewScreenState.Loading -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        is PreviewScreenState.Content -> PreviewScreenContent(current.book) {
            viewModel.onIntent(PreviewScreenIntent.Import(uri))
        }

        PreviewScreenState.UnsupportedFormat -> PreviewErrorContent(
            title = R.string.add_book_unsupported_title,
            message = R.string.add_book_unsupported_message,
            onClose = { navController.navigateUp() }
        )

        PreviewScreenState.CannotOpen -> PreviewErrorContent(
            title = R.string.add_book_error_title,
            message = R.string.add_book_error_message,
            onClose = { navController.navigateUp() }
        )
    }
}