package com.healthradar.app.presentation.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically

// Animation durations
object AnimationDurations {
    const val Fast = 150
    const val Medium = 300
    const val Slow = 500
    const val ExtraSlow = 800
}

// Common animation specs
val FastTween = tween<Float>(
    durationMillis = AnimationDurations.Fast,
    easing = FastOutSlowInEasing
)

val MediumTween = tween<Float>(
    durationMillis = AnimationDurations.Medium,
    easing = FastOutSlowInEasing
)

val SlowTween = tween<Float>(
    durationMillis = AnimationDurations.Slow,
    easing = LinearOutSlowInEasing
)

val SpringSpec = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessLow
)

// Screen transition animations
val ScreenEnterTransition = slideInHorizontally(
    initialOffsetX = { it },
    animationSpec = tween(AnimationDurations.Medium)
) + fadeIn(animationSpec = tween(AnimationDurations.Medium))

val ScreenExitTransition = slideOutHorizontally(
    targetOffsetX = { -it },
    animationSpec = tween(AnimationDurations.Medium)
) + fadeOut(animationSpec = tween(AnimationDurations.Medium))

val ScreenPopEnterTransition = slideInHorizontally(
    initialOffsetX = { -it },
    animationSpec = tween(AnimationDurations.Medium)
) + fadeIn(animationSpec = tween(AnimationDurations.Medium))

val ScreenPopExitTransition = slideOutHorizontally(
    targetOffsetX = { it },
    animationSpec = tween(AnimationDurations.Medium)
) + fadeOut(animationSpec = tween(AnimationDurations.Medium))

// Bottom sheet animations
val BottomSheetEnterTransition = slideInVertically(
    initialOffsetY = { it },
    animationSpec = tween(AnimationDurations.Medium)
) + fadeIn(animationSpec = tween(AnimationDurations.Medium))

val BottomSheetExitTransition = slideOutVertically(
    targetOffsetY = { it },
    animationSpec = tween(AnimationDurations.Medium)
) + fadeOut(animationSpec = tween(AnimationDurations.Medium))

// Dialog animations
val DialogEnterTransition = fadeIn(
    animationSpec = tween(AnimationDurations.Fast)
)

val DialogExitTransition = fadeOut(
    animationSpec = tween(AnimationDurations.Fast)
)