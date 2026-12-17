package me.alexandervortex.shelfie.feature.catalogue.preview

import me.alexandervortex.shelfie.domain.model.CatalogueItemModel
import me.alexandervortex.shelfie.feature.catalogue.model.CatalogueItemUIModel
import me.alexandervortex.shelfie.core.ui.preview.BookPreviewFactory.getTitles

object CataloguePreviewData {

    fun getBooks(): List<CatalogueItemUIModel.Model> {
        return getTitles().map {
            CatalogueItemUIModel.Model(
                data = CatalogueItemModel(
                    id = "id",
                    localPath = "path",
                    title = it.firstOrNull().orEmpty(),
                    author = it.lastOrNull(),
                    year = (1800..2010).random().toString(),
                    scrollIndex = 9,
                    elements = 20
                ),
                isChecked = listOf(true, false).random(),
            )
        }
    }
}