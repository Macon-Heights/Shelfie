package me.alexandervortex.shelfie.feature.preview

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import me.alexandervortex.shelfie.data.repository.BookRepository
import me.alexandervortex.shelfie.domain.exception.UnsupportedBookFormatException
import javax.inject.Inject

@HiltViewModel
class PreviewScreenViewModel
@Inject constructor(
    private val bookRepository: BookRepository
) : ViewModel() {

    private val _state = MutableStateFlow<PreviewScreenState>(PreviewScreenState.Loading)
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<PreviewScreenEffect>()
    val effect = _effect.asSharedFlow()

    private var previewJob: Job? = null

    fun onIntent(intent: PreviewScreenIntent) {
        when (intent) {
            is PreviewScreenIntent.Add -> loadPreview(intent.uri)
            is PreviewScreenIntent.Import -> importBook(intent.uri)
        }
    }

    private fun loadPreview(uri: Uri?) {
        previewJob?.cancel()
        if (uri == null) {
            _state.value = PreviewScreenState.CannotOpen
            return
        }

        _state.value = PreviewScreenState.Loading
        previewJob = viewModelScope.launch {
            try {
                _state.value = PreviewScreenState.Content(bookRepository.previewBook(uri))
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    private fun importBook(uri: Uri?) {
        if (uri == null || _state.value !is PreviewScreenState.Content) return

        _state.value = PreviewScreenState.Loading
        previewJob = viewModelScope.launch {
            try {
                bookRepository.addBook(uri)
                _effect.emit(PreviewScreenEffect.ShowToast("Book added"))
                _effect.emit(PreviewScreenEffect.Close)
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    private fun showError(error: Exception) {
        if (error is CancellationException) throw error
        _state.value = when (error) {
            is UnsupportedBookFormatException -> PreviewScreenState.UnsupportedFormat
            else -> PreviewScreenState.CannotOpen
        }
    }
}
