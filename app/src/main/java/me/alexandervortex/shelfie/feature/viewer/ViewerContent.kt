package me.alexandervortex.shelfie.feature.viewer

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch
import androidx.hilt.navigation.compose.hiltViewModel
import me.alexandervortex.shelfie.BuildConfig
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews
import me.alexandervortex.shelfie.domain.model.Footnote
import me.alexandervortex.shelfie.domain.model.ParsedBookModel
import me.alexandervortex.shelfie.domain.model.ProgressBookModel
import me.alexandervortex.shelfie.domain.model.ProgressModel
import me.alexandervortex.shelfie.domain.model.ReadingPosition
import me.alexandervortex.shelfie.feature.settings.LocalAppSettings
import me.alexandervortex.shelfie.feature.settings.SettingsScreen
import me.alexandervortex.shelfie.feature.settings.SettingsViewModel
import me.alexandervortex.shelfie.feature.viewer.component.ComponentUI
import me.alexandervortex.shelfie.feature.viewer.component.FootnoteSheet
import me.alexandervortex.shelfie.feature.viewer.component.PlayerUI
import me.alexandervortex.shelfie.feature.viewer.component.SectionsUI
import me.alexandervortex.shelfie.feature.viewer.model.UI
import me.alexandervortex.shelfie.feature.viewer.mvi.ViewerIntent
import me.alexandervortex.shelfie.feature.viewer.mvi.ViewerState
import me.alexandervortex.shelfie.feature.viewer.preview.ViewerPreviewData.getBookDocument
import me.alexandervortex.shelfie.feature.viewer.preview.getTitleInfo

private const val PLAYER_HEADER_PADDING = 80

@Composable
fun ViewerContent(
    state: ViewerState,
    listState: LazyListState,
    onIntent: (ViewerIntent) -> Unit,
    onSettingsClick: () -> Unit,
) {
    val book = state.book
    var selectedFootnote by remember(book?.id) { mutableStateOf<Footnote?>(null) }
    val padding = LocalAppSettings.padding.current.dp
    val safeTop = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
    val scope = rememberCoroutineScope()
    val readingPosition = remember(listState) {
        derivedStateOf { listState.readingPosition() }
    }.value
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomEnd
    ) {
        LazyColumn(
            userScrollEnabled = !state.serviceState.isPlaying,
            state = listState,
            horizontalAlignment = Alignment.Start,
            contentPadding = PaddingValues(
                start = padding,
                top = padding + PLAYER_HEADER_PADDING.dp + safeTop,
                end = padding,
                bottom = padding,
            ),
            modifier = Modifier
                .fillMaxSize()
                .animateContentSize(tween())
        ) {
            val sections: List<UI> = book?.elements.orEmpty()
            itemsIndexed(
                sections,
                key = { index, item ->
                    index
                }
            ) { index, section ->
                AnimatedContent(
                    targetState = section,
                    transitionSpec = {
                        fadeIn(tween()) togetherWith fadeOut(tween())
                    },
                    label = "section_item_$index"
                ) { animated ->
                    val isCurrentElement = state.serviceState.position.index == index
                    ComponentUI(
                        modifier = Modifier
                            .clickable {
                                onIntent(ViewerIntent.ToggleMenu)
                            }
                            .animateItem(placementSpec = tween()),
                        element = animated,
                        isCurrentElement = isCurrentElement,
                        partIndex = state.serviceState.position.partIndex,
                        onFootnoteClick = { selectedFootnote = it }
                    )
                }
            }
        }

        PlayerUI(
            visible = state.isMenuVisible,
            state = state.serviceState,
            index = readingPosition?.index ?: 0,
            elements = book?.elements?.size ?: 0,
            settingsAction = { onSettingsClick.invoke() },
            playPauseAction = { onIntent(ViewerIntent.TogglePlayPause(readingPosition?.index ?: 0)) },
            timerAction = { onIntent(ViewerIntent.ToggleTimer) },
            speedAction = { onIntent(ViewerIntent.ToggleSpeed) },
            sectionsAction = { onIntent(ViewerIntent.Sections) },
            nextAction = { onIntent(ViewerIntent.Next) }
        )
        val color = getColors().primary

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .fillMaxHeight(READING_LINE_FRACTION),
            verticalArrangement = Arrangement.Bottom,
        ) {
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                color.copy(alpha = 0f),
                                color.copy(alpha = 1f),
                                color.copy(alpha = 0f),
                            )
                        )
                    )
            )
        }
    }

    selectedFootnote?.let { note ->
        FootnoteSheet(text = note.text, onDismiss = { selectedFootnote = null })
    }

    if (state.isSettingsVisible) {
        val viewModel = hiltViewModel<SettingsViewModel>()
        Dialog(onDismissRequest = { onIntent(ViewerIntent.ToggleSettings) }) {
            SettingsScreen(viewModel)
        }
    }

    if (state.isSectionsVisible) {
        val dismissSections = { onIntent(ViewerIntent.ToggleSections) }
        Dialog(onDismissRequest = dismissSections) {
            SectionsUI(
                items = book?.elements.orEmpty(),
                currentElementIndex = readingPosition?.index ?: book?.readingPosition?.index ?: 0,
                isPlaybackActive = state.serviceState.isPlaying,
                onDismiss = dismissSections,
                onChapterClick = { index ->
                    scope.launch {
                        listState.scrollToReadingPosition(ReadingPosition(index))
                        book?.takeIf { it.id.isNotBlank() }?.let {
                            onIntent(
                                ViewerIntent.SaveReadingPosition(
                                    it.id,
                                    listState.readingPosition() ?: ReadingPosition(index),
                                )
                            )
                        }
                        dismissSections()
                    }
                },
            )
        }
    }
}

@CombinedPreviews
@Composable
fun MediaViewerPreview() {
    CombinedPreviews {
        val factory = ViewerUIFactory()

        val parsedBookModel = ParsedBookModel(
            titleInfo = getTitleInfo(),
            document = getBookDocument()
        )
        val progressBookModel = ProgressBookModel(
            id = "",
            localPath = "",
            progress = ProgressModel(),
            book = parsedBookModel
        )
        val bookUI = factory.getBookUIModel(progressBookModel)

        ViewerContent(
            state = ViewerState(
                isSectionsVisible = true,
                book = bookUI,
            ),
            listState = LazyListState(),
            onIntent = {}, {}
        )
    }
}
