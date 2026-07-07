package com.iuriirodyk.newsfeed.post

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
import com.iuriirodyk.newsfeed.post.model.PostUiState
import com.iuriirodyk.newsfeed.ui.theme.PostTypography
import com.iuriirodyk.newsfeed.ui.theme.Silver

@Composable
fun PostScreen(
    modifier: Modifier = Modifier,
    onPostClick: (Int) -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    val viewModel = hiltViewModel<PostViewModel>()
    val state by viewModel.postListState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.observePosts()
        viewModel.loadPosts()
    }

    LaunchedEffect(state.errorMessage) {
        if (!state.errorMessage.isNullOrEmpty() && state.posts.isNotEmpty()) {
            onShowSnackbar(state.errorMessage!!)
            viewModel.clearError()
        }
    }

    PostScreenContent(modifier, state, { viewModel.loadPosts() }, onPostClick)
}

@Composable
fun PostScreenContent(
    modifier: Modifier = Modifier,
    state: PostUiState,
    onRefresh: () -> Unit,
    onPostClick: (Int) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            modifier = Modifier.padding(horizontal = 40.dp, vertical = 16.dp),
            style = PostTypography.titleLarge,
            text = "Feed"
        )

        // Cached data warning (Error is present, but we HAVE data)
        if (!state.errorMessage.isNullOrEmpty()) {
            if (state.posts.isNotEmpty()) {
                Box(
                    modifier = Modifier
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

        // First loading Error is present, and we have NO data
        if (!state.errorMessage.isNullOrEmpty() && state.posts.isEmpty()) {
            Column(
                modifier = modifier.fillMaxSize(),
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

        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.posts.size) { index ->
                    val post = state.posts[index]

                    PostItem(
                        modifier = Modifier.padding(16.dp),
                        post = post,
                        onPostClick = { onPostClick(post.id) }
                    )
                }
            }

            // Initial generic center loading spinner if the list is completely empty
            if (state.isLoading && state.posts.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("loadingSpinner"),
                )
            }
        }
    }
}