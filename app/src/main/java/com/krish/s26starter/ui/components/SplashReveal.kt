package com.krish.s26starter.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LaylaLaunchReveal(
    modifier: Modifier = Modifier,
    onRevealComplete: () -> Unit = {},
) {
    var visible by remember { mutableStateOf(true) }
    val emblemScale = remember { Animatable(0.76f) }
    val emblemAlpha = remember { Animatable(0f) }
    val wordmarkAlpha = remember { Animatable(0f) }
    val ringProgress = remember { Animatable(0.55f) }

    LaunchedEffect(Unit) {
        launch {
            emblemScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            )
        }
        launch {
            emblemAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420),
            )
        }
        launch {
            ringProgress.animateTo(
                targetValue = 1.25f,
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            )
        }
        delay(220)
        wordmarkAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 380),
        )
        delay(450)
        visible = false
        delay(340)
        onRevealComplete()
    }

    val ringColor = MaterialTheme.colorScheme.primary
    val accentDotColor = MaterialTheme.colorScheme.secondary

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(320, easing = FastOutSlowInEasing)) +
            scaleOut(targetScale = 1.05f, animationSpec = tween(320, easing = FastOutSlowInEasing)),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            // Subtle expanding soft aura ring
            Canvas(modifier = Modifier.size(180.dp)) {
                val radius = (size.minDimension / 2f) * ringProgress.value
                val ringAlpha = (1.25f - ringProgress.value).coerceIn(0f, 0.35f)
                drawCircle(
                    color = ringColor.copy(alpha = ringAlpha),
                    radius = radius,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .size(76.dp)
                        .scale(emblemScale.value)
                        .alpha(emblemAlpha.value),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primary,
                    tonalElevation = 4.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(44.dp)) {
                            val strokeColor = Color(0xFFF5F2EC)
                            // Minimal architectural "L" + warm clay dot
                            drawLine(
                                color = strokeColor,
                                start = Offset(size.width * 0.28f, size.height * 0.20f),
                                end = Offset(size.width * 0.28f, size.height * 0.78f),
                                strokeWidth = 5.5.dp.toPx(),
                            )
                            drawLine(
                                color = strokeColor,
                                start = Offset(size.width * 0.22f, size.height * 0.78f),
                                end = Offset(size.width * 0.76f, size.height * 0.78f),
                                strokeWidth = 5.5.dp.toPx(),
                            )
                            drawCircle(
                                color = accentDotColor,
                                radius = 4.5.dp.toPx(),
                                center = Offset(size.width * 0.68f, size.height * 0.26f),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Layla",
                    modifier = Modifier.alpha(wordmarkAlpha.value),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 30.sp,
                    letterSpacing = 1.2.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "calm space, locally yours",
                    modifier = Modifier.alpha(wordmarkAlpha.value * 0.75f),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.6.sp,
                )
            }
        }
    }
}
