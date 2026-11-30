package com.zc.phonoplayer.feature.library.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEvent

/**
 * How a page opened from a tab (an album, an artist) comes and goes.
 *
 * It slides in from the end edge, fully opaque, over the screen behind, which
 * drifts a quarter of the way the other way, so the two never show through
 * each other. Back runs it in reverse: the page slides off towards the end
 * and the screen behind drifts back. A predictive back swipe drags the page
 * away from the edge the swipe started at, following the finger.
 *
 * Tabs keep their crossfade: this is set only on the pages' entries. Pages
 * outside this feature (Settings) use it too, so every page moves alike.
 */
public val SlidingPage: Map<String, Any> =
    NavDisplay.transitionSpec {
        slideIntoContainer(SlideDirection.Start, PageMotion) togetherWith
            slideOutOfContainer(SlideDirection.Start, PageMotion) { it / PARALLAX_FRACTION }
    } + NavDisplay.popTransitionSpec {
        slideIntoContainer(SlideDirection.End, PageMotion) { it / PARALLAX_FRACTION } togetherWith
            slideOutOfContainer(SlideDirection.End, PageMotion)
    } + NavDisplay.predictivePopTransitionSpec { swipeEdge ->
        // Away from the edge the finger came from: a swipe from the right edge moves left.
        val away = when (swipeEdge) {
            NavigationEvent.EDGE_LEFT -> SlideDirection.Right
            NavigationEvent.EDGE_RIGHT -> SlideDirection.Left
            else -> SlideDirection.End
        }
        slideIntoContainer(away, GestureMotion) { it / PARALLAX_FRACTION } togetherWith
            slideOutOfContainer(away, GestureMotion)
    }

/** The screen behind moves a quarter as far as the page. */
private const val PARALLAX_FRACTION = 4

private const val PAGE_MILLIS = 400

/** Material's emphasized curve: a quick start that settles gently. */
private val PageMotion = tween<IntOffset>(PAGE_MILLIS, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f))

/** Linear, so a predictive back swipe moves the page in step with the finger. */
private val GestureMotion = tween<IntOffset>(PAGE_MILLIS, easing = LinearEasing)
