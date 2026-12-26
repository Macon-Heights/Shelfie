package me.alexandervortex.shelfie.feature.viewer.component

import android.os.SystemClock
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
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
                    .clipNShadow(SHAPE_BOTTOM_L)
                    .background(getColors().surfaceVariant)
                    .padding(bottom = 12.dp)
                    .padding(horizontal = 12.dp)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            ) {
                state.title?.let { title ->
                    Text(
                        textAlign = TextAlign.Center,
                        text = title,
                        modifier = Modifier.fillMaxWidth()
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

                    PlayerIconButton(IC_PLAYER_SECTIONS, contentDescription = stringResource(R.string.chapters_title), onClick = sectionsAction)
                    TimerButton(state.timerDeadlineElapsedRealtime, onClick = timerAction)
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
                    PlayerIconButton(IC_PLAYER_SPEED, state.speed.text, onClick = speedAction)
                    PlayerIconButton(IC_SETTINGS, contentDescription = stringResource(R.string.settings_title), onClick = settingsAction)
                }
                ProgressUI(index, elements)
                Spacer(Modifier.size(8.dp))
            }
        }
    }
}

@Composable
private fun TimerButton(deadline: Long?, onClick: () -> Unit) {
    var now by remember(deadline) { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(deadline) {
        if (deadline == null) return@LaunchedEffect
        while (true) {
            now = SystemClock.elapsedRealtime()
            val remaining = deadline - now
            if (remaining <= 0L) break
            delay((remaining % 1_000L).takeIf { it > 0L } ?: 1_000L)
        }
    }

    val description = stringResource(R.string.player_timer)
    PlayerButton(onClick = onClick) { color ->
        if (deadline == null) {
            Icon(IC_PLAYER_TIMER, contentDescription = description, tint = color)
        } else {
            val remainingText = formatTimerRemaining(deadline - now)
            Text(
                text = remainingText,
                modifier = Modifier.semantics { contentDescription = "$description: $remainingText" },
                color = color,
                fontSize = 11.sp,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

internal fun formatTimerRemaining(remainingMillis: Long): String {
    val seconds = remainingMillis.coerceAtLeast(0L).let { (it + 999L) / 1_000L }
    val hours = seconds / 3_600L
    val minutes = (seconds / 60L) % 60L
    val remainder = seconds % 60L

    return when {
        hours > 0L -> "$hours:${minutes.toString().padStart(2, '0')}m"
        minutes > 0L -> "$minutes:${remainder.toString().padStart(2, '0')}s"
        else -> "${remainder}s"
    }
}

@Composable
private fun PlayerIconButton(
    icon: ImageVector,
    label: String? = null,
    contentDescription: String? = null,
    onClick: () -> Unit,
) {
    PlayerButton(label = label, onClick = onClick) { color ->
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = color,
        )
    }
}

@Composable
private fun PlayerButton(
    label: String? = null,
    onClick: () -> Unit,
    content: @Composable (Color) -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ButtonUI(
            containerColor = getColors().secondary,
            contentColor = getColors().onSecondary,
            modifierAfter = Modifier
                .size(BUTTON_SMALL.dp)
                .clickable(onClick = onClick),
            content = content,
        )
        if (!label.isNullOrEmpty()) {
            Spacer(Modifier.size(8.dp))
            Text(
                color = getColors().onSurfaceVariant,
                text = label, fontSize = 14.sp, lineHeight = 14.sp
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
                        timerDeadlineElapsedRealtime = SystemClock.elapsedRealtime() + 20 * 60_000L,
                        position = SpeechPosition(index = 3),
                    ),
            ),
            listState = LazyListState(),
            onIntent = {},{}
        )
    }
}