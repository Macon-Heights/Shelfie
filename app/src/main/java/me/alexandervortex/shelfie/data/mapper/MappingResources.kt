package me.alexandervortex.shelfie.data.mapper

import me.alexandervortex.shelfie.domain.model.Footnote

data class MappingResources(
    val binaries: Map<String, ByteArray>,
    val footnotes: Map<String, Footnote> = emptyMap(),
)
