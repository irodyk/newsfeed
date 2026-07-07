package com.iuriirodyk.newsfeed.postdetails

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iuriirodyk.newsfeed.postdetails.model.CommentUiModel

@Composable
fun CommentItem(comment: CommentUiModel) {

    Column(
        modifier = Modifier.fillMaxWidth()
            .height(100.dp)
            .padding(vertical = 24.dp, horizontal = 16.dp)
    ) {
        Text(comment.name)
        Text(comment.email)
        Text(comment.body)
    }
}