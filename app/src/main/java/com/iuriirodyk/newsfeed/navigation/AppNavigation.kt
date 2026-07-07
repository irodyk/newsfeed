package com.iuriirodyk.newsfeed.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.iuriirodyk.newsfeed.post.PostScreen
import com.iuriirodyk.newsfeed.postdetails.PostDetailsScreen

@Composable
fun AppNavigation(
    modifier: Modifier,
    onShowSnackbar: (String) -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = PostRoute
    ) {
        composable<PostRoute> {
            PostScreen(
                modifier = modifier,
                onPostClick = { postId ->
                    navController.navigate(PostDetailsRoute(postId))
                },
                onShowSnackbar = onShowSnackbar
            )
        }

        composable<PostDetailsRoute> { backStackEntry ->
            val routeData: PostDetailsRoute = backStackEntry.toRoute()

            PostDetailsScreen(
                modifier = modifier,
                postId = routeData.postId,
                onShowSnackbar = onShowSnackbar
            )
        }
    }
}