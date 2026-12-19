package me.alexandervortex.shelfie.domain.model

/** A source-declared anchor. The same HTML ID may occur in multiple EPUB files. */
data class SourceAnchor(
    val resourcePath: String,
    val id: String,
)

data class BookDocument(
    val children: List<BookNode>,
)

sealed interface BookNode {
    val anchor: SourceAnchor?

    data class Section(
        override val anchor: SourceAnchor? = null,
        val title: RichText?,
        val children: List<BookNode>,
        val titleAnchor: SourceAnchor? = null,
    ) : BookNode

    data class Paragraph(
        override val anchor: SourceAnchor? = null,
        val content: RichText,
    ) : BookNode

    data class Heading(
        override val anchor: SourceAnchor? = null,
        val level: Int,
        val content: RichText,
    ) : BookNode

    data class Image(
        override val anchor: SourceAnchor? = null,
        val image: ImageModel,
    ) : BookNode

    data class Group(
        override val anchor: SourceAnchor? = null,
        val kind: GroupKind,
        val children: List<BookNode>,
    ) : BookNode

    data class EmptyLine(
        override val anchor: SourceAnchor? = null,
    ) : BookNode
}

sealed interface GroupKind {
    data object Quote : GroupKind
    data object Poem : GroupKind
    data object Stanza : GroupKind
    data object Epigraph : GroupKind

    data class Other(
        val sourceTag: String,
    ) : GroupKind
}

data class RichText(
    val parts: List<InlineNode>,
) {
    val plainText: String
        get() = parts.joinToString("") { part ->
            when (part) {
                is InlineNode.Text -> part.text
                InlineNode.LineBreak -> "\n"
            }
        }
}

sealed interface InlineNode {
    data class Text(
        val text: String,
        val marks: Set<TextStyleUIModel> = emptySet(),
        val link: String? = null,
    ) : InlineNode

    data object LineBreak : InlineNode
}
