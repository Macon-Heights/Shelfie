package me.alexandervortex.shelfie.feature.catalogue.model

import me.alexandervortex.shelfie.domain.model.CatalogueItemModel

sealed interface CatalogueItemUIModel {

    data class Model(
        val isChecked: Boolean,
        val data: CatalogueItemModel,
    ) : CatalogueItemUIModel

    data object Skeleton : CatalogueItemUIModel
}