package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlowText
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.SmartMeasureViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashView(viewModel: SmartMeasureViewModel) {
    var loadingPercent by remember { mutableStateOf(0) }
    val pulseAlpha = rememberInfiniteTransition(label = "pulse")
    val alphaAnim by pulseAlpha.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    LaunchedEffect(Unit) {
        // Linear loading sweep simulation
        for (i in 1..100 step 4) {
            loadingPercent = i
            delay(40)
        }
        delay(200)
        viewModel.navigateTo(AppScreen.Home)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground),
        contentAlignment = Alignment.Center
    ) {
        // Tech background lines
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, CyberPrimary.copy(alpha = 0.5f), Color.Transparent)
                        )
                    )
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Interactive glowing icon
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(CyberSurface)
                    .alpha(alphaAnim),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DeveloperBoard,
                    contentDescription = "System Core",
                    tint = CyberSecondary,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            GlowText(
                text = "SMARTMEASURE PRO",
                fontSize = 28.sp,
                color = CyberPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "COGNITIVE MATH ENGINE v1.0",
                color = CyberTextDim,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Loading bar
            Box(
                modifier = Modifier
                    .width(200.dp)
                    .height(6.dp)
                    .background(Color.Gray.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(200.dp * (loadingPercent / 100f))
                        .background(
                            Brush.horizontalGradient(
                                listOf(CyberPrimary, CyberSecondary)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "CORE RECTIFIER STABLE // $loadingPercent%",
                color = CyberSecondary,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.alpha(alphaAnim)
            )
        }
    }
}
