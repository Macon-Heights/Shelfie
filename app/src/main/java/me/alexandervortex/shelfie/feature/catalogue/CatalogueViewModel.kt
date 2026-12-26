package me.alexandervortex.shelfie.feature.catalogue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.alexandervortex.shelfie.BuildConfig
import me.alexandervortex.shelfie.data.repository.BookRepository
import me.alexandervortex.shelfie.feature.catalogue.mvi.CatalogueEffect
import me.alexandervortex.shelfie.feature.catalogue.mvi.CatalogueIntent
import me.alexandervortex.shelfie.feature.catalogue.mvi.CatalogueState
import me.alexandervortex.shelfie.feature.update.UpdateManager
import me.alexandervortex.shelfie.feature.update.UpdateRepository
import me.alexandervortex.shelfie.feature.catalogue.model.CatalogueItemUIModel
import javax.inject.Inject

@HiltViewModel
class CatalogueViewModel
@Inject constructor(
    private val repository: BookRepository,
    private val factory: CatalogueUIFactory,
    private val updateRepository: UpdateRepository,
    private val updateManager: UpdateManager,
) : ViewModel() {

    private val _state = MutableStateFlow(CatalogueState(isLoading = true))
    val state = _state.asStateFlow()
    private val _effect = MutableSharedFlow<CatalogueEffect>()
    val effect = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            launch {
                repository.getCatalogueItems().collect { dbBooks ->
                    _state.update { current ->
                        val updatedBooks = dbBooks.map { dbBook ->
                            factory.getCatalogueItemUIModel(dbBook)
                        }
                        current.copy(books = updatedBooks, isLoading = false)
                    }
                }
            }
            launch { checkForUpdates() }
        }
    }

    fun onIntent(intent: CatalogueIntent) {
        when (intent) {
            is CatalogueIntent.RemoveBook -> removeBook(intent.id)
            is CatalogueIntent.ClickUpdate -> {
                approveUpdate()
            }
        }
    }

    private suspend fun checkForUpdates() {
        val update = updateRepository.getAvailableUpdate(BuildConfig.VERSION_NAME)
        if (update != null) {
            _state.update { it.copy(pendingUpdate = update) }
        }
    }

    private fun approveUpdate() {
        val update = _state.value.pendingUpdate ?: return
        viewModelScope.launch {
            _effect.emit(CatalogueEffect.ShowToast("Downloading update..."))
        }
        updateManager.downloadAndInstall(update)
    }

    private fun removeBook(id: String) = viewModelScope.launch {
        val book = _state.value.books
            .filterIsInstance<CatalogueItemUIModel.Model>()
            .firstOrNull { it.data.id == id }
            ?.data ?: return@launch

        repository.removeCatalogueItems(listOf(book))
        _effect.emit(CatalogueEffect.ShowToast("Book removed"))
    }
}
