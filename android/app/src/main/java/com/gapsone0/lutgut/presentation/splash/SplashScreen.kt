package com.gapsone0.lutgut.presentation.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gapsone0.lutgut.R
import com.gapsone0.lutgut.core.di.ServiceLocator
import com.gapsone0.lutgut.core.theme.DuskDeep
import com.gapsone0.lutgut.core.theme.DuskMid
import com.gapsone0.lutgut.core.theme.SplashCaption
import com.gapsone0.lutgut.core.theme.SplashSubtitle
import com.gapsone0.lutgut.core.theme.SplashTitle
import com.gapsone0.lutgut.core.theme.SunGold
import com.gapsone0.lutgut.core.theme.Terracotta
import com.gapsone0.lutgut.core.ui.AppBackdrop

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }

    val decor = rememberInfiniteTransition(label = "splashDecor")
    val halo by decor.animateFloat(
        initialValue = 0.12f,
        targetValue = 0.26f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splashHalo"
    )
    val drift by decor.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splashDrift"
    )
    val travel by decor.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splashTravel"
    )

    val appear = remember { MutableTransitionState(false) }
    appear.targetState = true

    AppBackdrop(
        overlay = Brush.verticalGradient(
            listOf(
                DuskDeep.copy(alpha = 0.95f),
                DuskMid.copy(alpha = 0.91f),
                Terracotta.copy(alpha = 0.86f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(
                    modifier = Modifier
                        .width(240.dp)
                        .height(196.dp)
                ) {
                    val stripeHeight = 14.dp.toPx()
                    val gap = 24.dp.toPx()
                    for (index in 0 until 3) {
                        val top = size.height * 0.26f + index * gap
                        val shift = drift * density * (1f + index * 0.4f)
                        drawRoundRect(
                            color = Terracotta.copy(alpha = 0.22f),
                            topLeft = Offset(size.width * 0.12f + shift, top),
                            size = Size(size.width * 0.76f, stripeHeight),
                            cornerRadius = CornerRadius(stripeHeight * 0.5f, stripeHeight * 0.5f)
                        )
                    }
                    val arcWidth = size.width * 0.84f
                    val x = size.width * 0.08f + arcWidth * travel
                    val lift = size.height * 0.16f
                    val curve = 4f * travel * (1f - travel)
                    val y = size.height * 0.84f - lift * curve * 2f
                    drawCircle(
                        color = SunGold,
                        radius = 5.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
                Spacer(
                    modifier = Modifier
                        .size(196.dp)
                        .clip(CircleShape)
                        .background(SunGold.copy(alpha = halo))
                )
                BrandLogo(appear = appear)
            }
            Spacer(modifier = Modifier.height(30.dp))
            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.displaySmall.copy(
                    shadow = Shadow(
                        color = DuskDeep.copy(alpha = 0.5f),
                        offset = Offset(0f, 3f),
                        blurRadius = 6f
                    )
                ),
                color = SplashTitle,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.splash_tagline),
                style = MaterialTheme.typography.labelMedium,
                color = SplashSubtitle.copy(alpha = 0.82f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = SunGold,
                trackColor = DuskDeep.copy(alpha = 0.55f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.labelSmall,
                color = SplashCaption.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun BrandLogo(appear: MutableTransitionState<Boolean>) {
    AnimatedVisibility(
        visibleState = appear,
        enter = scaleIn(
            animationSpec = spring(dampingRatio = 0.55f, stiffness = 260f),
            initialScale = 0.86f
        ) + fadeIn(tween(420))
    ) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(148.dp)
        )
    }
}
