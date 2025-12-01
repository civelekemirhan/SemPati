package com.wexec.sempati.feature.main.component.reels

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.wexec.sempati.feature.main.component.data.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainReelsScreen() {
    val pagerState = rememberPagerState(pageCount = { mockPostList.size })

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Black
    ) { paddingValues ->

        VerticalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) { page ->
            val post = mockPostList[page]


            when (post) {

                is LostPost -> LostPostReelLayout(post)
                is AdoptionPost -> AdoptionPostReelLayout(post)
                is CaretakerRequestPost -> CaretakerPostReelLayout(post)
                is StandartPost -> StandartPostReelLayout(post)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun PreviewMainReelsScreen() {
    MainReelsScreen()
}