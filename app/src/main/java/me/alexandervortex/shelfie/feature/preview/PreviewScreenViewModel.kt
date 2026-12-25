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

    private var requestJob: Job? = null

    fun onIntent(intent: PreviewScreenIntent) {
        when (intent) {
            is PreviewScreenIntent.Add -> loadPreview(intent.uri)
            is PreviewScreenIntent.Import -> importBook(intent.uri)
        }
    }

    private fun loadPreview(uri: Uri?) = execute(uri) {
        _state.value = PreviewScreenState.Content(bookRepository.previewBook(it))
    }

    private fun importBook(uri: Uri?) {
        if (_state.value !is PreviewScreenState.Content) return

        execute(uri) {
            bookRepository.addBook(it)
            _effect.emit(PreviewScreenEffect.ShowToast("Book added"))
            _effect.emit(PreviewScreenEffect.Close)
        }
    }

    private fun execute(uri: Uri?, action: suspend (Uri) -> Unit) {
        requestJob?.cancel()
        if (uri == null) {
            _state.value = PreviewScreenState.CannotOpen
            return
        }

        _state.value = PreviewScreenState.Loading
        requestJob = viewModelScope.launch {
            try {
                action(uri)
            } catch (e: CancellationException) {
                throw e
            } catch (_: UnsupportedBookFormatException) {
                _state.value = PreviewScreenState.UnsupportedFormat
            } catch (_: Exception) {
                _state.value = PreviewScreenState.CannotOpen
            }
        }
    }
}
