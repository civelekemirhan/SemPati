package com.wexec.sempati.feature.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wexec.sempati.R
import com.wexec.sempati.ui.theme.colorBackgroundWelcome
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onNavigate: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState { onboardingData.size }
    val scope = rememberCoroutineScope()

    fun finishOnboarding() {
        viewModel.completeOnboarding()
        onNavigate()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.colorBackgroundWelcome,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                OnboardingPage(onboardingData[page])
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Column(horizontalAlignment = Alignment.Start) {

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        onboardingData.forEachIndexed { index, _ ->
                            Box(
                                modifier = Modifier
                                    .size(if (pagerState.currentPage == index) 12.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (pagerState.currentPage == index) Color.White
                                        else Color.White.copy(alpha = 0.5f)
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (pagerState.currentPage != onboardingData.lastIndex) {
                        TextButton(onClick = { finishOnboarding() }) {
                            Text(
                                text = "Skip",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                Box(contentAlignment = Alignment.Center) {
                    val progress = (pagerState.currentPage + 1f) / onboardingData.size.toFloat()

                    Canvas(modifier = Modifier.size(60.dp)) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.3f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = 6f,
                                cap = StrokeCap.Round
                            )
                        )
                        drawArc(
                            color = Color.White,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = 6f,
                                cap = StrokeCap.Round
                            )
                        )
                    }

                    IconButton(
                        onClick = {
                            if (pagerState.currentPage == onboardingData.lastIndex) {
                                finishOnboarding()
                            } else {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f))
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (pagerState.currentPage == onboardingData.lastIndex)
                                    R.drawable.ic_check
                                else
                                    R.drawable.outline_arrow_forward_ios_24
                            ),
                            contentDescription = "Next",
                            tint = Color.Black
                        )
                    }
                }
            }
        }
    }
}