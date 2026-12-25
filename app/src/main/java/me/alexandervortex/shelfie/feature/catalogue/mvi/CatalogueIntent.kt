package me.alexandervortex.shelfie.feature.catalogue.mvi

sealed interface CatalogueIntent {
    data class ToggleRemoveMode(val id: String? = null) : CatalogueIntent
    data class ToggleBookCheck(val id: String) : CatalogueIntent
    data object RemoveChecked : CatalogueIntent
    data object ClickUpdate : CatalogueIntent
}
