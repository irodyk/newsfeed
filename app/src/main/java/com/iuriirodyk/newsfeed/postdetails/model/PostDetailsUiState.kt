package com.iuriirodyk.newsfeed.postdetails.model

data class PostDetailsUiState (
    val isLoading: Boolean = false,
    val isCachedCopy: Boolean = false,
    val postDetails: PostDetailsUiModel? = null,
    val errorMessage: String? = null
)