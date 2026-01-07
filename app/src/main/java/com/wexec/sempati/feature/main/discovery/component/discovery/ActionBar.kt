package com.wexec.sempati.feature.main.discovery.component.discovery

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.sempati.R

@Composable
fun ActionBar(
    isLiked: Boolean,
    likeCount: String,
    commentCount: String,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val heartIcon =
            if (isLiked) R.drawable.reshot_icon_heart_nz4p6xs2bv else R.drawable.heart_thin_icon
        val heartTint = if (isLiked) Color.Red else Color.Black

        Icon(
            painter = painterResource(id = heartIcon),
            contentDescription = "Beğen",
            tint = heartTint,
            modifier = Modifier
                .size(28.dp)
                .clickable { onLikeClick() }
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = likeCount,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.width(16.dp))

        Icon(
            painter = painterResource(id = R.drawable.speech_bubble_line_icon),
            contentDescription = "Yorum",
            tint = Color.Black,
            modifier = Modifier
                .size(26.dp)
                .clickable { onCommentClick() }
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = commentCount,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SimpleBadge(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        color = Color.Gray,
        modifier = Modifier
            .border(1.dp, Color.LightGray, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}