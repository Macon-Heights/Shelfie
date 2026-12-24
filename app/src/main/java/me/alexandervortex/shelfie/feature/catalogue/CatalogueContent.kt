package me.alexandervortex.shelfie.feature.catalogue

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import me.alexandervortex.shelfie.R
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.feature.catalogue.mvi.CatalogueState
import me.alexandervortex.shelfie.feature.update.AppUpdate
import me.alexandervortex.shelfie.domain.model.CatalogueItemModel
import me.alexandervortex.shelfie.core.ui.component.BUTTON_BIG
import me.alexandervortex.shelfie.core.ui.component.ButtonUI
import me.alexandervortex.shelfie.feature.catalogue.component.CatalogueItemUI
import me.alexandervortex.shelfie.core.ui.component.ConfirmationUI
import me.alexandervortex.shelfie.core.ui.component.EmptyStateUI
import me.alexandervortex.shelfie.core.ui.component.TitleUI
import me.alexandervortex.shelfie.feature.catalogue.model.CatalogueItemUIModel
import me.alexandervortex.shelfie.core.ui.preview.BookPreviewFactory.getTitles
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews
import me.alexandervortex.shelfie.core.ui.theme.IC_ADD
import me.alexandervortex.shelfie.core.ui.theme.IC_DELETE

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CatalogueContent(
    state: CatalogueState,
    onBookOpen: (CatalogueItemUIModel.Model) -> Unit = {},
    onToggleBookCheck: (CatalogueItemUIModel.Model) -> Unit = {},
    onTogglePopup: (Boolean) -> Unit = {},
    onToggleRemoveMode: (CatalogueItemUIModel.Model) -> Unit = {},
    onAddClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    updateClick: () -> Unit = {},
) {
    val books = if (state.isLoading) {
        List(9) { CatalogueItemUIModel.Skeleton }
    } else {
        state.books
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomEnd
    ) {
        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier
                .fillMaxSize()
                .animateContentSize(tween())
        ) {
            item(key = "catalogue:title") {
                TitleUI(
                    modifier = Modifier.padding(vertical = 64.dp),
                    text = AnnotatedString(stringResource(R.string.catalogue_title))
                )
            }
            if (state.pendingUpdate != null) {
                item(key = "catalogue:update") {
                    val model = CatalogueItemUIModel.Model(
                        isChecked = false, data = CatalogueItemModel(
                            author = stringResource(
                                R.string.update_dialog_subtitle,
                                state.pendingUpdate.versionName
                            ),
                            title = stringResource(R.string.update_dialog_title),
                            id = "",
                            localPath = "",
                            year = ""
                        )
                    )
                    CatalogueItemUI(
                        isRemoveMode = state.isRemoveMode,
                        model = model,
                        modifier = Modifier
                            .animateItem(
                                fadeInSpec = tween(), fadeOutSpec = tween(), placementSpec = tween()
                            )
                            .clickable {
                                updateClick.invoke()
                            },
                    )
                }
            }
            when {
                books.isEmpty() -> item(key = "catalogue:empty") { EmptyStateUI(R.string.catalogue_empty) }
                else -> {
                    itemsIndexed(
                        books,
                        key = { index, book ->
                            when (book) {
                                is CatalogueItemUIModel.Model -> "book:${book.data.id}"
                                CatalogueItemUIModel.Skeleton -> "skeleton:${index}"
                            }
                        }
                    ) { index, book ->
                        val bookModifier = if (book is CatalogueItemUIModel.Model) Modifier
                            .combinedClickable(
                                onClick = {
                                    if (state.isRemoveMode) {
                                        onToggleBookCheck(book)
                                    } else {
                                        onBookOpen(book)
                                    }
                                },
                                onLongClick = { onToggleRemoveMode(book) }
                            ) else Modifier

                        AnimatedContent(
                            targetState = book,
                            transitionSpec = {
                                fadeIn(tween()) togetherWith fadeOut(tween())
                            },
                            label = "book_item_$index"
                        ) { animated ->
                            CatalogueItemUI(
                                isRemoveMode = state.isRemoveMode,
                                model = animated,
                                modifier = bookModifier.animateItem(
                                    fadeInSpec = tween(),
                                    fadeOutSpec = tween(),
                                    placementSpec = tween()
                                )
                            )
                        }
                    }
                }
            }
            item(key = "catalogue:footer") {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 64.dp)
                        .padding(bottom = 32.dp)
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Bottom
                            )
                        )
                )
            }
        }
        val icon = if (state.isRemoveMode) IC_DELETE else IC_ADD
        val containerColor = if (state.isRemoveMode) getColors().error else null
        val contentColor = if (state.isRemoveMode) getColors().onError else null
        ButtonUI(
            modifier = Modifier
                .padding(32.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
            contentColor = contentColor,
            containerColor = containerColor,
            modifierAfter = Modifier
                .size(BUTTON_BIG.dp)
                .clickable {
                    if (state.isRemoveMode) {
                        onTogglePopup.invoke(true)
                    } else {
                        onAddClick.invoke()
                    }
                },
            content = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = it
                )
            }
        )
        /*
        if (state.pendingUpdate != null) {
            ConfirmationUI(
                title = stringResource(R.string.update_dialog_title),
                subtitle = stringResource(R.string.update_dialog_subtitle, state.pendingUpdate.versionName),
                approveText = stringResource(R.string.update_dialog_approve),
                declineText = stringResource(R.string.update_dialog_decline),
                onApprove = onApproveUpdate,
                onDecline = onDismissUpdate
            )
        }
        */
        if (state.isPopup) {
            Dialog(onDismissRequest = { onTogglePopup(false) }) {
                ConfirmationUI(
                    title = stringResource(R.string.catalogue_remove_title),
                    subtitle = stringResource(R.string.catalogue_remove_subtitle),
                    approveText = stringResource(R.string.catalogue_remove_yes),
                    declineText = stringResource(R.string.catalogue_remove_no),
                    onApprove = {
                        onDeleteClick.invoke()
                        onTogglePopup(false)
                    },
                    onDecline = {
                        onTogglePopup(false)
                    }
                )
            }
        }
    }
}

@Composable
@CombinedPreviews
private fun PreviewCatalogue() {
    CombinedPreviews {
        val books: List<CatalogueItemUIModel> = getTitles().mapIndexed { index, title ->
            CatalogueItemUIModel.Model(
                false, CatalogueItemModel(
                    id = "preview-book-${index}",
                    localPath = "",
                    title = title.first(),
                    author = title.last(),
                    year = "",
                )
            )
        }
        val updateMoodel = AppUpdate(
            versionName = "1.26.11",
            downloadUrl = "",
            changelog = "This is changelog",
            size = 12L
        )
        val state = CatalogueState(
            false,
            false,
            books = books,
            pendingUpdate = updateMoodel
        )
        CatalogueContent(state)
    }
}