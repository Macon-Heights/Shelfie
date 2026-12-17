package me.alexandervortex.shelfie.feature.catalogue.preview

import androidx.compose.runtime.Composable
import me.alexandervortex.shelfie.feature.catalogue.component.CatalogueItemUI
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews

@Composable
@CombinedPreviews
private fun CatalogueProgressPreview() {
    val model = CataloguePreviewData.getBooks().random()
    val kek = model.copy(
        data = model.data.copy(
            scrollIndex = 20,
            elements = 100
        )
    )
    CombinedPreviews {
        CatalogueItemUI(false, kek)
    }
}