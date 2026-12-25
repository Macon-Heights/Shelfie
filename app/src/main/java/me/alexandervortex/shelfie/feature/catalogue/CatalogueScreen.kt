package me.alexandervortex.shelfie.feature.catalogue

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import me.alexandervortex.shelfie.R
import me.alexandervortex.shelfie.feature.catalogue.mvi.CatalogueEffect
import me.alexandervortex.shelfie.feature.catalogue.mvi.CatalogueIntent
import me.alexandervortex.shelfie.feature.catalogue.mvi.CatalogueState
import me.alexandervortex.shelfie.app.navigation.AddBookRoute
import me.alexandervortex.shelfie.app.navigation.ConfirmationRoute
import me.alexandervortex.shelfie.app.navigation.MediaViewerRoute
import me.alexandervortex.shelfie.domain.model.CatalogueItemModel
import me.alexandervortex.shelfie.feature.catalogue.model.CatalogueItemUIModel
import me.alexandervortex.shelfie.core.ui.preview.BookPreviewFactory.getTitles
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews

private const val REMOVE_CONFIRMATION_RESULT = "catalogue.remove.confirmation"

@Composable
fun CatalogueScreen(
    vm: CatalogueViewModel,
    nav: NavHostController,
    backStackEntry: NavBackStackEntry,
) {
    val context = LocalContext.current
    val state by vm.state.collectAsStateWithLifecycle()

    val removeConfirmation = ConfirmationRoute(
        resultKey = REMOVE_CONFIRMATION_RESULT,
        title = stringResource(R.string.catalogue_remove_title),
        subtitle = stringResource(R.string.catalogue_remove_subtitle),
        approveText = stringResource(R.string.catalogue_remove_yes),
        declineText = stringResource(R.string.catalogue_remove_no)
    )

    LaunchedEffect(backStackEntry, vm) {
        backStackEntry.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (backStackEntry.savedStateHandle.remove<Boolean>(REMOVE_CONFIRMATION_RESULT) == true) {
                vm.onIntent(CatalogueIntent.RemoveChecked)
            }
        }
    }

    BackHandler(enabled = state.isRemoveMode) {
        vm.onIntent(CatalogueIntent.ToggleRemoveMode())
    }

    LaunchedEffect(Unit) {
        vm.effect.collect { effect ->
            when (effect) {
                is CatalogueEffect.ShowToast -> Toast.makeText(
                    context,
                    effect.message,
                    Toast.LENGTH_LONG
                ).show()

                is CatalogueEffect.NavigateTo -> nav.navigate(effect.route)
            }
        }
    }

    val contract = ActivityResultContracts.OpenDocument()
    val picker = rememberLauncherForActivityResult(contract) { uri ->
        uri ?: return@rememberLauncherForActivityResult

        val intent = Intent.FLAG_GRANT_READ_URI_PERMISSION
        try {
            context.contentResolver.takePersistableUriPermission(uri, intent)
        } catch (_: SecurityException) {
            // todo picker exception here
        }
        nav.navigate(AddBookRoute(uri).route)
    }

    CatalogueContent(
        state = state,
        onBookOpen = { nav.navigate(MediaViewerRoute(it.data.id).route) },
        onToggleBookCheck = { vm.onIntent(CatalogueIntent.ToggleBookCheck(it.data.id)) },
        onToggleRemoveMode = { vm.onIntent(CatalogueIntent.ToggleRemoveMode(it.data.id)) },
        onAddClick = { picker.launch(arrayOf("text/*", "application/*")) },
        onDeleteClick = {
            nav.navigate(removeConfirmation.route) {
                launchSingleTop = true
            }
        },
        updateClick = { vm.onIntent(CatalogueIntent.ClickUpdate) },
    )
}

@Composable
@CombinedPreviews
private fun PreviewCatalogue() {
    CombinedPreviews {
        val books: List<CatalogueItemUIModel> = getTitles().map { title ->
            CatalogueItemUIModel.Model(
                false, CatalogueItemModel(
                    id = "",
                    localPath = "",
                    title = title.first(),
                    author = title.last(),
                    year = "",
                )
            )
        }
        val state = CatalogueState(books = books)
        CatalogueContent(state)
    }
}
