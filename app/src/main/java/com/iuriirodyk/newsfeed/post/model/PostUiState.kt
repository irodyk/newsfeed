package com.iuriirodyk.newsfeed.post.model

data class PostUiState (
    val isLoading: Boolean = false,
    val isCachedCopy: Boolean = false,
    val posts: List<PostUiModel> = emptyList(),
    val errorMessage: String? = null
)