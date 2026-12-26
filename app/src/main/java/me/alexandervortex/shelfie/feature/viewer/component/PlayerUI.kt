package me.alexandervortex.shelfie.feature.viewer.component

import me.alexandervortex.shelfie.core.ui.component.ProgressUI
import me.alexandervortex.shelfie.core.ui.component.ButtonUI
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.alexandervortex.shelfie.R
import me.alexandervortex.shelfie.core.ui.component.BUTTON_BIG
import me.alexandervortex.shelfie.core.ui.component.BUTTON_SMALL
import me.alexandervortex.shelfie.core.ui.ext.clipNShadow
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.feature.playback.MediaServiceState
import me.alexandervortex.shelfie.feature.playback.SpeechPosition
import me.alexandervortex.shelfie.feature.settings.model.SpeechRateValue
import me.alexandervortex.shelfie.feature.settings.model.TimerValue
import me.alexandervortex.shelfie.feature.viewer.ViewerContent
import me.alexandervortex.shelfie.feature.viewer.preview.ViewerPreviewData.getBookUI
import me.alexandervortex.shelfie.feature.viewer.preview.ViewerPreviewData.playingState
import me.alexandervortex.shelfie.feature.viewer.mvi.ViewerState
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews
import me.alexandervortex.shelfie.core.ui.theme.IC_PLAYER_NEXT
import me.alexandervortex.shelfie.core.ui.theme.IC_PLAYER_PAUSE
import me.alexandervortex.shelfie.core.ui.theme.IC_PLAYER_PLAY
import me.alexandervortex.shelfie.core.ui.theme.IC_PLAYER_SECTIONS
import me.alexandervortex.shelfie.core.ui.theme.IC_PLAYER_SPEED
import me.alexandervortex.shelfie.core.ui.theme.IC_PLAYER_TIMER
import me.alexandervortex.shelfie.core.ui.theme.IC_SETTINGS
import me.alexandervortex.shelfie.core.ui.theme.SHAPE_BOTTOM_L
import me.alexandervortex.shelfie.core.ui.theme.SHAPE_TOP_L

@Composable
fun PlayerUI(
    visible: Boolean,
    state: MediaServiceState,
    index: Int,
    elements: Int,
    settingsAction: () -> Unit,
    playPauseAction: () -> Unit,
    timerAction: () -> Unit,
    speedAction: () -> Unit,
    sectionsAction: () -> Unit,
    nextAction: () -> Unit,
    onHeaderHeightChanged: (Int) -> Unit,
) {

    Column(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(initialOffsetY = { -it }),
            exit = slideOutVertically(targetOffsetY = { -it })
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { onHeaderHeightChanged(it.height) }
                    .clipNShadow(SHAPE_BOTTOM_L)
                    .background(getColors().surfaceVariant)
                    .padding(bottom = 12.dp)
                    .padding(horizontal = 12.dp)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.End
                ) {
                    state.title?.let {
                        Text(
                            textAlign = TextAlign.Center,
                            text = state.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(end = 16.dp)
                        )
                    }
                    ButtonUI(
                        modifier = Modifier.clickable { settingsAction.invoke() },
                        modifierAfter = Modifier,
                        containerColor = getColors().surfaceVariant,
                        contentColor = getColors().onSurfaceVariant,
                        content = { color ->
                            Icon(
                                imageVector = IC_SETTINGS,
                                contentDescription = null,
                                tint = color
                            )
                        }
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clipNShadow(SHAPE_TOP_L)
                    .background(getColors().surfaceVariant)
                    .padding(top = 12.dp)
                    .padding(horizontal = 12.dp)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val playPauseIcon = if (state.isPlaying) IC_PLAYER_PAUSE else IC_PLAYER_PLAY

                    ButtonWithLabel(IC_PLAYER_SECTIONS, contentDescription = stringResource(R.string.chapters_title)) { sectionsAction.invoke() }
                    ButtonWithLabel(IC_PLAYER_TIMER, state.timer.text) { timerAction.invoke() }
                    ButtonUI(
                        modifierAfter = Modifier
                            .size(BUTTON_BIG.dp)
                            .clickable { playPauseAction.invoke() },
                        content = {
                            Icon(
                                imageVector = playPauseIcon,
                                contentDescription = null,
                                tint = it
                            )
                        }
                    )
                    ButtonWithLabel(IC_PLAYER_SPEED, state.speed.text) { speedAction.invoke() }
                    ButtonWithLabel(IC_PLAYER_NEXT) { nextAction.invoke() }
                }
                ProgressUI(index, elements)
                Spacer(Modifier.size(8.dp))
            }
        }
    }
}

@Composable
private fun ButtonWithLabel(
    playPauseIcon: ImageVector,
    text: String? = null,
    contentDescription: String? = null,
    playPauseAction: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ButtonUI(
            containerColor = getColors().secondary,
            contentColor = getColors().onSecondary,
            modifierAfter = Modifier
                .size(BUTTON_SMALL.dp)
                .clickable { playPauseAction.invoke() },
            content = {
                Icon(
                    imageVector = playPauseIcon,
                    contentDescription = contentDescription,
                    tint = it
                )
            }
        )
        if (text.isNullOrEmpty().not()) {
            Spacer(Modifier.size(8.dp))
            Text(
                color = getColors().onSurfaceVariant,
                text = text.orEmpty(), fontSize = 14.sp, lineHeight = 14.sp
            )
            Spacer(Modifier.size(8.dp))
        }
    }
}

@CombinedPreviews
@Composable
fun MediaViewerPreview2() {
    CombinedPreviews {
        val bookUI = getBookUI()
        ViewerContent(
            state = ViewerState(
                book = bookUI,
                serviceState = playingState()
                    .copy(
                        title = "Frankenstein",
                        speed = SpeechRateValue.FAST,
                        timer = TimerValue.MIN_20,
                        position = SpeechPosition(index = 3),
                    ),
            ),
            listState = LazyListState(),
            onIntent = {},{}
        )
    }
}