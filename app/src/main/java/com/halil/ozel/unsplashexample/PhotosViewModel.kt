package com.halil.ozel.unsplashexample

import androidx.compose.runtime.key
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.halil.ozel.unsplashexample.data.Photo
import com.halil.ozel.unsplashexample.data.UnsplashService
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class PhotosState(
    val query: String = "",
    val photos: List<Photo> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasMore: Boolean = true,
)

class PhotosViewModel(
    private val accessKey: String = BuildConfig.UNSPLASH_ACCESS_KEY,
    private val service: UnsplashService = UnsplashService.create(accessKey),
) : ViewModel() {
    private val _state = MutableStateFlow(PhotosState())
    val state = _state.asStateFlow()

    private var page = 0
    private var request: Job? = null

    init {
        loadMore()
    }

    /** Searches all of Unsplash. An empty text shows the latest photos again. */
    fun search(text: String) {
        request?.cancel()
        page = 0
        _state.value = PhotosState(query = text.trim())
        loadMore()
    }

    fun loadMore() {
        val current = _state.value
        if (current.isLoading || !current.hasMore) return
        if (accessKey.isBlank()) {
            _state.update { it.copy(error = "Add UNSPLASH_ACCESS_KEY to local.properties and build the app again.") }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }
        request = viewModelScope.launch {
            try {
                val next = page + 1
                val (photos, hasMore) = load(current.query, next)
                page = next
                _state.update {
                    // New photos move the pages, so one can come twice.
                    it.copy(photos = (it.photos + photos).distinctBy(Photo::id), isLoading = false, hasMore = hasMore)
                }
            } catch (_: IOException) {
                _state.update { it.copy(isLoading = false, error = "No connection. Check the internet and try again.") }
            } catch (error: HttpException) {
                _state.update { it.copy(isLoading = false, error = message(error.code())) }
            }
        }
    }

    private suspend fun load(query: String, page: Int): Pair<List<Photo>, Boolean> =
        if (query.isEmpty()) {
            val photos = service.latest(page)
            photos to photos.isNotEmpty()
        } else {
            val result = service.search(query, page)
            result.results to (page < result.totalPages)
        }

    private fun message(status: Int) = when (status) {
        401 -> "Unsplash does not know this access key."
        403 -> "The hourly limit of the access key is used up. Try again later."
        else -> "Unsplash answered with error $status."
    }
}
