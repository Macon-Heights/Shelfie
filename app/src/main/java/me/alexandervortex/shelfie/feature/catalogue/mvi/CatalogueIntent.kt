package me.alexandervortex.shelfie.feature.catalogue.mvi

sealed interface CatalogueIntent {
    data class RemoveBook(val id: String) : CatalogueIntent
    data object ClickUpdate : CatalogueIntent
}
