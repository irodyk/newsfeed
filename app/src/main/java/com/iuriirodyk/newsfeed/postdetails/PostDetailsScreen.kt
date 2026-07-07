package com.iuriirodyk.newsfeed.postdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.iuriirodyk.newsfeed.post.PostItem
import com.iuriirodyk.newsfeed.postdetails.model.PostDetailsUiState
import com.iuriirodyk.newsfeed.ui.theme.PostTypography
import com.iuriirodyk.newsfeed.ui.theme.Silver

@Composable
fun PostDetailsScreen(
    modifier: Modifier,
    postId: Int,
    onShowSnackbar: (String) -> Unit
) {

    val viewModel = hiltViewModel<PostDetailsViewModel>()
    val state by viewModel.postDetailsUiState.collectAsState()

    LaunchedEffect(postId) {
        viewModel.observePostDetails(postId)
        viewModel.refreshPostDetails(postId)
    }

    LaunchedEffect(Unit) {
        onShowSnackbar(state.errorMessage!!)
        viewModel.clearError()
    }

    PostDetailsScreenContent(
        modifier = modifier,
        state = state,
        onRefresh = { viewModel.refreshPostDetails(postId) }
    )
}

@Composable
fun PostDetailsScreenContent(
    modifier: Modifier = Modifier,
    state: PostDetailsUiState,
    onRefresh: () -> Unit
) {
    PullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh = onRefresh,
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.postDetails != null) {
                item {
                    PostItem(
                        modifier = modifier.fillMaxWidth(),
                        post = state.postDetails!!.post,
                        onPostClick = {}
                    )
                }
            }

            if (!state.errorMessage.isNullOrEmpty() && state.postDetails?.comments.isNullOrEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillParentMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = state.errorMessage)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onRefresh
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }

            items(
                count = state.postDetails?.comments?.size ?: 0
            ) { index ->
                val comment = state.postDetails?.comments?.get(index)!!

                CommentItem(
                    comment = comment
                )
            }
        }

        // Initial generic center loading spinner if the list is completely empty
        if (state.isLoading && state.postDetails?.comments.isNullOrEmpty()) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .testTag("loadingSpinner")
            )
        }
    }

    if (!state.errorMessage.isNullOrEmpty()) {
        if (state.postDetails != null) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .background(Silver)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Showing cached data",
                    style = PostTypography.labelSmall,
                    color = Color.Black
                )
            }
        }
    }
}