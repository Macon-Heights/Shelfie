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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowRight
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
import me.alexandervortex.shelfie.feature.viewer.model.UI

internal data class ChapterEntry(
    val elementIndex: Int,
    val title: String,
    val level: Int,
)

/** Keep the original element indexes: LazyColumn uses these exact positions. */
internal fun chapterEntries(elements: List<UI>): List<ChapterEntry> =
    elements.mapIndexedNotNull { index, element ->
        val heading = element as? UI.Heading ?: return@mapIndexedNotNull null
        val title = heading.content.parts.joinToString("") { it.text }
            .replace(Regex("\\s+"), " ")
            .trim()
        title.takeIf { it.any(Char::isLetterOrDigit) }?.let {
            ChapterEntry(index, it, heading.level.coerceIn(1, 6))
        }
    }

@Composable
fun SectionsUI(
    items: List<UI>,
    currentElementIndex: Int,
    isPlaybackActive: Boolean,
    onChapterClick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val chapters = remember(items) { chapterEntries(items) }
    val currentChapter = chapters.lastOrNull { it.elementIndex <= currentElementIndex }?.elementIndex
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp),
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerHigh,
        tonalElevation = 4.dp,
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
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
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.chapters_close))
                }
            }

            HorizontalDivider(color = colors.outlineVariant)

            if (chapters.isEmpty()) {
                Text(
                    stringResource(R.string.chapters_empty),
                    modifier = Modifier.padding(32.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    itemsIndexed(chapters, key = { _, chapter -> chapter.elementIndex }) { number, chapter ->
                        val isCurrent = chapter.elementIndex == currentChapter
                        val background = if (isCurrent) colors.primaryContainer else Color.Transparent
                        val foreground = if (isCurrent) colors.onPrimaryContainer else colors.onSurface

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(background)
                                .semantics { selected = isCurrent }
                                .clickable(
                                    enabled = !isPlaybackActive,
                                    role = Role.Button,
                                    onClick = { onChapterClick(chapter.elementIndex) },
                                )
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                (number + 1).toString().padStart(2, '0'),
                                modifier = Modifier.width(32.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCurrent) colors.primary else colors.onSurfaceVariant,
                            )
                            Spacer(Modifier.width((chapter.level - 1).coerceAtMost(4).times(8).dp))
                            Text(
                                chapter.title,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge,
                                color = foreground,
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Icon(
                                if (isCurrent) Icons.Default.Check else Icons.Default.KeyboardArrowRight,
                                contentDescription = if (isCurrent) stringResource(R.string.chapters_current) else null,
                                tint = if (isCurrent) colors.primary else colors.onSurfaceVariant,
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
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}
