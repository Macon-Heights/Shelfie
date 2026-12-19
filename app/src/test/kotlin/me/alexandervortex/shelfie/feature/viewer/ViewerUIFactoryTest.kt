package me.alexandervortex.shelfie.feature.viewer

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.data.forAll
import io.kotest.data.headers
import io.kotest.data.row
import io.kotest.data.table
import me.alexandervortex.shelfie.testutil.transformerTest
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.paragraphComplexEpubModel
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.paragraphComplexModel
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.paragraphEmptyModel
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.paragraphWithTextModel
import me.alexandervortex.shelfie.feature.viewer.ViewerUIFactoryTestData.uiComplex
import me.alexandervortex.shelfie.feature.viewer.ViewerUIFactoryTestData.uiComplexEpub
import me.alexandervortex.shelfie.feature.viewer.ViewerUIFactoryTestData.uiEmpty
import me.alexandervortex.shelfie.feature.viewer.ViewerUIFactoryTestData.uiWithText
import me.alexandervortex.shelfie.domain.model.BookDocument
import me.alexandervortex.shelfie.domain.model.ParsedBookModel
import me.alexandervortex.shelfie.domain.model.ProgressBookModel
import me.alexandervortex.shelfie.domain.model.ProgressModel
import me.alexandervortex.shelfie.feature.viewer.model.BookUIModel
import me.alexandervortex.shelfie.feature.viewer.model.UI
import me.alexandervortex.shelfie.feature.viewer.preview.getTitleInfo

class ViewerUIFactoryTest : BehaviorSpec({
    val factory = ViewerUIFactory()

    forAll(
        table(
            headers("ui", "model", "name"),
            row(uiEmpty(), paragraphEmptyModel().toProgressBookModel(), "paragraph empty"),
            row(uiWithText(), paragraphWithTextModel().toProgressBookModel(), "paragraph with text"),
            row(uiComplex(), paragraphComplexModel().toProgressBookModel(), "paragraph complex"),
            row(uiComplexEpub(), paragraphComplexEpubModel().toProgressBookModel(), "paragraph complex epub"),
        )
    ) { ui: BookUIModel?, model: ProgressBookModel, name: String ->

        transformerTest(ui, name) {
            factory.getBookUIModel(model)?.withoutNodeIds()
        }
    }
})

private fun BookDocument.toProgressBookModel() = ProgressBookModel(
    id = "id",
    localPath = "path",
    progress = ProgressModel(),
    book = ParsedBookModel(
        titleInfo = getTitleInfo(),
        document = this
    )
)

/** Existing golden fixtures cover visual output, not the new navigation identities. */
private fun BookUIModel.withoutNodeIds() = copy(elements = elements.map { element ->
    when (element) {
        is UI.Heading -> element.copy(id = null)
        is UI.ComplexText -> element.copy(id = null)
        else -> element
    }
})
