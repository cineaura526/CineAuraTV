package com.cineaura.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cineaura.R
import com.cineaura.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay

private const val INTRO_MS = 5000

/** Five-second launch credit: logo, then app name, then creator, then fade out. */
@Composable
internal fun CreatorIntro(modifier: Modifier = Modifier, onFinished: () -> Unit) {
    val reduceMotion = LocalReduceMotion.current
    val time = remember { Animatable(0f) }
    val focus = remember { FocusRequester() }
    val finish by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        runCatching { focus.requestFocus() }
        if (reduceMotion) delay(INTRO_MS.toLong())
        else time.animateTo(INTRO_MS.toFloat(), tween(INTRO_MS, easing = LinearEasing))
        finish()
    }

    // Progress of one step, read only inside graphicsLayer so nothing recomposes per frame.
    fun step(start: Int, length: Int): Float =
        if (reduceMotion) 1f
        else FastOutSlowInEasing.transform(((time.value - start) / length).coerceIn(0f, 1f))

    fun exit(): Float = if (reduceMotion) 1f else 1f - step(4500, 500)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focus)
            .focusable()
            .onPreviewKeyEvent { true },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer { alpha = exit() }
        ) {
            Image(
                painter = painterResource(R.drawable.cineaura_logo_e),
                contentDescription = null,
                modifier = Modifier.size(150.dp).graphicsLayer {
                    val p = step(200, 900)
                    alpha = p
                    scaleX = 0.7f + 0.3f * p
                    scaleY = scaleX
                }
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "CineAura",
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer {
                    val p = step(1100, 700)
                    alpha = p
                    translationY = (1f - p) * 24.dp.toPx()
                }
            )
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier.size(width = 180.dp, height = 2.dp)
                    .graphicsLayer { scaleX = step(1800, 700) }
                    .background(Color(0xFFFF3550))
            )
            Spacer(Modifier.height(14.dp))
            Text(
                "Created by Athul Krishna",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 20.sp,
                modifier = Modifier.graphicsLayer {
                    val p = step(2200, 800)
                    alpha = p
                    translationY = (1f - p) * 16.dp.toPx()
                }
            )
        }
    }
}
