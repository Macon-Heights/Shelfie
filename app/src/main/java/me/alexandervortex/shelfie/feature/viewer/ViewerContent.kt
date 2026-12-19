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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch
import androidx.hilt.navigation.compose.hiltViewModel
import me.alexandervortex.shelfie.BuildConfig
import me.alexandervortex.shelfie.R
import androidx.compose.ui.res.stringResource
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews
import me.alexandervortex.shelfie.domain.model.ParsedBookModel
import me.alexandervortex.shelfie.domain.model.ProgressBookModel
import me.alexandervortex.shelfie.domain.model.ProgressModel
import me.alexandervortex.shelfie.domain.model.ReadingPosition
import me.alexandervortex.shelfie.feature.settings.LocalAppSettings
import me.alexandervortex.shelfie.feature.settings.SettingsScreen
import me.alexandervortex.shelfie.feature.settings.SettingsViewModel
import me.alexandervortex.shelfie.feature.viewer.component.ComponentUI
import me.alexandervortex.shelfie.feature.viewer.component.PlayerUI
import me.alexandervortex.shelfie.feature.viewer.component.SectionsUI
import me.alexandervortex.shelfie.feature.viewer.model.UI
import me.alexandervortex.shelfie.feature.viewer.mvi.ViewerIntent
import me.alexandervortex.shelfie.feature.viewer.mvi.ViewerState
import me.alexandervortex.shelfie.feature.viewer.preview.ViewerPreviewData.getBookDocument
import me.alexandervortex.shelfie.feature.viewer.preview.getTitleInfo

@Composable
fun ViewerContent(
    state: ViewerState,
    listState: LazyListState,
    onIntent: (ViewerIntent) -> Unit,
    onSettingsClick: () -> Unit,
) {
    val book = state.book
    val padding = LocalAppSettings.padding.current
    val scope = rememberCoroutineScope()
    var openNote by remember(book?.id) { mutableStateOf<String?>(null) }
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
            contentPadding = PaddingValues(padding.dp),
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
                        onLinkClick = { href ->
                            if (book?.footnotes?.containsKey(href) == true) openNote = href
                        },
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
        if (BuildConfig.DEBUG && book?.id?.isNotBlank() == true) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .fillMaxHeight(READING_LINE_FRACTION),
                verticalArrangement = Arrangement.Bottom,
            ) {
                Spacer(Modifier.fillMaxWidth().height(1.dp).background(getColors().onBackground))
            }
        }
    }

    openNote?.let { key ->
        book?.footnotes?.get(key)?.let { note ->
            AlertDialog(
                onDismissRequest = { openNote = null },
                title = { Text(stringResource(R.string.footnote_title)) },
                text = {
                    Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) {
                        Text(note, fontSize = LocalAppSettings.fontSize.current.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { openNote = null }) {
                        Text(stringResource(R.string.footnote_close))
                    }
                },
            )
        }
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
                onChapterClick = selectChapter@{ nodeId ->
                    val index = book?.elements?.indexOfFirst {
                        it is UI.Heading && it.id == nodeId
                    } ?: -1
                    if (index < 0) return@selectChapter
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
