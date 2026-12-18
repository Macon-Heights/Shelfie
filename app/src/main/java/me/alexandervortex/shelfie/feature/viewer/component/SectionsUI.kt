package me.alexandervortex.shelfie.feature.viewer.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.alexandervortex.shelfie.R
import me.alexandervortex.shelfie.core.ui.theme.AppSpacing
import me.alexandervortex.shelfie.core.ui.theme.IC_CLOSE
import me.alexandervortex.shelfie.core.ui.theme.SHAPE_L
import me.alexandervortex.shelfie.core.ui.theme.SHAPE_M
import me.alexandervortex.shelfie.feature.viewer.model.UI

private val MAX_DIALOG_HEIGHT = 600.dp

internal data class ChapterEntry(
    val elementIndex: Int,
    val nodeId: String,
    val title: String,
    val level: Int,
)

/** Keep the original element indexes: LazyColumn uses these exact positions. */
internal fun chapterEntries(elements: List<UI>): List<ChapterEntry> =
    elements.mapIndexedNotNull { index, element ->
        val heading = element as? UI.Heading ?: return@mapIndexedNotNull null
        val nodeId = heading.nodeId ?: return@mapIndexedNotNull null
        val title = heading.content.parts.joinToString("") { it.text }
            .replace(Regex("\\s+"), " ")
            .trim()
        title.takeIf { it.any(Char::isLetterOrDigit) }?.let {
            ChapterEntry(index, nodeId, it, heading.level.coerceIn(1, 6))
        }
    }

@Composable
fun SectionsUI(
    items: List<UI>,
    currentElementIndex: Int,
    isPlaybackActive: Boolean,
    onChapterClick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val chapters = remember(items) { chapterEntries(items) }
    val currentChapter = chapters.lastOrNull { it.elementIndex <= currentElementIndex }?.elementIndex
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(max = MAX_DIALOG_HEIGHT),
        shape = SHAPE_L,
        color = colors.surfaceContainerHigh,
        tonalElevation = 4.dp,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = AppSpacing.xl,
                        end = AppSpacing.md,
                        top = AppSpacing.lg,
                        bottom = AppSpacing.md,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.chapters_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        stringResource(R.string.chapters_count, chapters.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(IC_CLOSE, contentDescription = stringResource(R.string.chapters_close))
                }
            }

            HorizontalDivider(color = colors.outlineVariant)

            if (chapters.isEmpty()) {
                Text(
                    stringResource(R.string.chapters_empty),
                    modifier = Modifier.padding(AppSpacing.xxl),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    contentPadding = PaddingValues(horizontal = AppSpacing.sm, vertical = AppSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    itemsIndexed(chapters, key = { _, chapter -> chapter.nodeId }) { number, chapter ->
                        val isCurrent = chapter.elementIndex == currentChapter
                        val background = if (isCurrent) colors.primaryContainer else Color.Transparent
                        val foreground = if (isCurrent) colors.onPrimaryContainer else colors.onSurface

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(SHAPE_M)
                                .background(background)
                                .semantics { selected = isCurrent }
                                .clickable(
                                    enabled = !isPlaybackActive,
                                    role = Role.Button,
                                    onClick = { onChapterClick(chapter.nodeId) },
                                )
                                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                (number + 1).toString().padStart(2, '0'),
                                modifier = Modifier.width(AppSpacing.xxl),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCurrent) colors.primary else colors.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(AppSpacing.sm * (chapter.level - 1).coerceAtMost(4)))
                            Text(
                                chapter.title,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge,
                                color = foreground,
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )

                        }
                    }
                }
            }

            HorizontalDivider(color = colors.outlineVariant)
            Text(
                stringResource(
                    if (isPlaybackActive) R.string.chapters_pause_playback else R.string.chapters_hint
                ),
                modifier = Modifier.padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}
