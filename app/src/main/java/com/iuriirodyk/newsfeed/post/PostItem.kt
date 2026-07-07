package com.iuriirodyk.newsfeed.post

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iuriirodyk.newsfeed.post.model.PostUiModel
import com.iuriirodyk.newsfeed.ui.theme.PostTypography

@Composable
fun PostItem(
    modifier: Modifier = Modifier,
    post: PostUiModel,
    onPostClick: (Int) -> Unit
) {
    Card(
        modifier = modifier,
        onClick = { onPostClick(post.id) },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                style = PostTypography.titleLarge,
                text = post.title
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                style = PostTypography.bodyLarge,
                text = post.body
            )
        }
    }
}