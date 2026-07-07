package com.iuriirodyk.newsfeed.post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iuriirodyk.domain.PostRepository
import com.iuriirodyk.domain.Resource
import com.iuriirodyk.domain.exception.NoNetworkException
import com.iuriirodyk.domain.model.Post
import com.iuriirodyk.newsfeed.post.mapper.toUiModel
import com.iuriirodyk.newsfeed.post.model.PostUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostViewModel @Inject constructor(
    private val postRepository: PostRepository
) : ViewModel() {

    private val _postListUiState = MutableStateFlow(PostUiState())
    val postListState = _postListUiState.asStateFlow()

    fun observePosts() {
        viewModelScope.launch {
            postRepository.observePosts().collect { resource ->
                when (resource) {
                    is Resource.Success<List<Post>> -> {
                        _postListUiState.update {
                            it.copy(
                                posts = resource.data.map { it.toUiModel() }
                            )
                        }
                    }
                    is Resource.Error -> {
                        val uiMessage = when (resource.exception) {
                            is NoNetworkException -> "Please check your internet connection."
                            else -> "An unexpected error occurred."
                        }
                        _postListUiState.update { it.copy(errorMessage = uiMessage) }
                    }
                }
            }
        }
    }

    fun loadPosts() {
        _postListUiState.update {
            it.copy(
                isLoading = true,
                isCachedCopy = false
            )
        }

        viewModelScope.launch {
            val resource = postRepository.refreshPosts()

            _postListUiState.update {
                it.copy(
                    isLoading = false
                )
            }

            if (resource is Resource.Error) {
                val uiMessage = when (resource.exception) {
                    is NoNetworkException -> "Please check your internet connection."
                    else -> "An unexpected error occurred."
                }
                _postListUiState.update {
                    it.copy(
                        errorMessage = uiMessage,
                        isLoading = false,
                        isCachedCopy = true
                    )
                }
            }
        }
    }

    fun clearError() {
        _postListUiState.update { it.copy(errorMessage = null) }
    }
}