package me.alexandervortex.shelfie.feature.viewer.ext

import me.alexandervortex.shelfie.feature.viewer.model.UI

@Deprecated("remove asap")
fun UI?.orEmpty(): List<UI> {
    return this?.let { listOf(it) } ?: emptyList()
}