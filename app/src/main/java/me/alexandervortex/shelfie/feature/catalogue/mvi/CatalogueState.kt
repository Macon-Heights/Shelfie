package me.alexandervortex.shelfie.feature.catalogue.mvi

import me.alexandervortex.shelfie.feature.update.AppUpdate
import me.alexandervortex.shelfie.feature.catalogue.model.CatalogueItemUIModel

data class CatalogueState(
    val isPopup: Boolean = false,
    val isRemoveMode: Boolean = false,
    val books: List<CatalogueItemUIModel> = emptyList(),
    val error: String? = null,
    val pendingUpdate: AppUpdate? = null,
    val isLoading: Boolean = false,
)
