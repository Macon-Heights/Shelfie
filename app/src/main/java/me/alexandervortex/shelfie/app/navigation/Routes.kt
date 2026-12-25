package me.alexandervortex.shelfie.app.navigation

import android.net.Uri

data class AddBookRoute(
    val uri: Uri
) {
    val route = "addbook?uri=${Uri.encode(uri.toString())}"

    companion object {
         val route = "addbook?uri={uri}"
    }
}

data object CatalogueRoute {

    val route = "catalogue"
}

data object SettingsRoute {

    val route = "settings"
}

data class MediaViewerRoute(
    val id: String,
) {

    val route = "viewer?id=${id}"
    val uriPattern = "https://shelfie.com/book/${id}"

    companion object {

        val route = "viewer?id={id}"
        val uriPattern = "https://shelfie.com/book/{id}"
    }
}

data class ConfirmationRoute(
    val resultKey: String,
    val title: String,
    val subtitle: String,
    val approveText: String,
    val declineText: String,
) {
    val route = "confirmation?resultKey=${Uri.encode(resultKey)}" +
        "&title=${Uri.encode(title)}" +
        "&subtitle=${Uri.encode(subtitle)}" +
        "&approveText=${Uri.encode(approveText)}" +
        "&declineText=${Uri.encode(declineText)}"

    companion object {
        const val route = "confirmation?resultKey={resultKey}&title={title}" +
            "&subtitle={subtitle}&approveText={approveText}&declineText={declineText}"
    }
}
