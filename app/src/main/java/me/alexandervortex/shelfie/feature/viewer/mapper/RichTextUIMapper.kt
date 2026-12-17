package me.alexandervortex.shelfie.feature.viewer.mapper

import me.alexandervortex.shelfie.domain.model.InlineNode
import me.alexandervortex.shelfie.domain.model.RichText
import me.alexandervortex.shelfie.domain.model.TextStyleUIModel
import me.alexandervortex.shelfie.feature.viewer.model.StyledText
import me.alexandervortex.shelfie.feature.viewer.model.UI

/**
 * Single source of truth for rich inline text -> viewer models.
 * Headings historically omit explicit line breaks; paragraphs retain them.
 */
internal fun RichText.toComplexText(includeLineBreaks: Boolean = true): UI.ComplexText {
    return UI.ComplexText(parts.mapNotNull { part ->
        when (part) {
            is InlineNode.Text -> {
                val marks = if (part.link == null) part.marks
                else part.marks + TextStyleUIModel.Link(part.link)
                StyledText(marks, part.text)
            }
            InlineNode.LineBreak -> {
                if (includeLineBreaks) StyledText(emptySet(), "\n") else null
            }
        }
    })
}
