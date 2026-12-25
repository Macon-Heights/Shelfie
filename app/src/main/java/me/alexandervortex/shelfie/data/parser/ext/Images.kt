package me.alexandervortex.shelfie.data.parser.ext

import me.alexandervortex.shelfie.domain.model.ByteImageModel

internal fun Map<String, ByteArray>.findImageBytes(reference: String): ByteArray? =
    this[reference] ?: this[reference.substringAfterLast("/")]

internal fun Map<String, ByteArray>.toGallery(): List<ByteImageModel> =
    values.distinct() // EPUB path and basename aliases reference the same byte array.
        .filter { it.isNotEmpty() }
        .map { ByteImageModel(it) }
