package com.iuriirodyk.newsfeed.postdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iuriirodyk.domain.PostRepository
import com.iuriirodyk.domain.Resource
import com.iuriirodyk.domain.exception.NoNetworkException
import com.iuriirodyk.domain.model.PostWithComments
import com.iuriirodyk.newsfeed.postdetails.mapper.toUiModel
import com.iuriirodyk.newsfeed.postdetails.model.PostDetailsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostDetailsViewModel @Inject constructor(
    private val postRepository: PostRepository
) : ViewModel() {

    private val _postDetailsUiState = MutableStateFlow(PostDetailsUiState())
    val postDetailsUiState = _postDetailsUiState.asStateFlow()

    fun observePostDetails(postId: Int) {
        viewModelScope.launch {
            postRepository.observePostWithComments(postId).collect { resource ->
                when (resource) {
                    is Resource.Success<PostWithComments> -> {
                        _postDetailsUiState.update {
                            it.copy(
                                isLoading = false,
                                postDetails = resource.data.toUiModel()
                            )
                        }
                    }
                    is Resource.Error -> {
                        val uiMessage = when (resource.exception) {
                            is NoNetworkException -> "Please check your internet connection."
                            else -> "An unexpected error occurred."
                        }
                        _postDetailsUiState.update { it.copy(errorMessage = uiMessage) }
                    }
                }
            }
        }
    }

    fun refreshPostDetails(postId: Int) {
        _postDetailsUiState.update { it.copy(
            isLoading = true,
            isCachedCopy = false
        )}

        viewModelScope.launch {
            val resource = postRepository.refreshComments(postId)

            _postDetailsUiState.update { it.copy(isLoading = false) }

            if (resource is Resource.Error) {
                val uiMessage = when (resource.exception) {
                    is NoNetworkException -> "Please check your internet connection."
                    else -> "An unexpected error occurred."
                }
                _postDetailsUiState.update { it.copy(errorMessage = uiMessage, isCachedCopy = true) }
            }
        }
    }

    fun clearError() {
        _postDetailsUiState.update { it.copy(errorMessage = null) }
    }
}