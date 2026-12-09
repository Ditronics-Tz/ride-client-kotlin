package com.example.ridepassenger2.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry

/** Expressive ease-out curve: fast response with a silky settle. */
internal val SmoothNavEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

private const val PushDurationMs = 300
private const val PopDurationMs = 260
private const val TabDurationMs = 240

private val AuthRoutes = setOf(
    Routes.ONBOARDING,
    Routes.SIGN_IN,
    Routes.CREATE_ACCOUNT,
    Routes.FORGOT_PASSWORD
)

private fun String?.baseRoute(): String? = this?.substringBefore('?')?.substringBefore('/')

private fun tabIndexOf(route: String?): Int? = when (route.baseRoute()) {
    Routes.HOME_MAP -> 0
    Routes.RIDE_HISTORY -> 1
    Routes.PROFILE, Routes.ACCOUNT -> 2
    else -> null
}

private fun tabDirection(fromTab: Int, toTab: Int): Int = when {
    toTab > fromTab -> 1
    toTab < fromTab -> -1
    else -> 0
}

private fun isAuthBoundaryCross(initialRoute: String?, targetRoute: String?): Boolean {
    val fromAuth = initialRoute.baseRoute() in AuthRoutes
    val toAuth = targetRoute.baseRoute() in AuthRoutes
    return fromAuth != toAuth
}

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.ridaEnterTransition(): EnterTransition {
    val initial = initialState.destination.route
    val target = targetState.destination.route

    val fromTab = tabIndexOf(initial)
    val toTab = tabIndexOf(target)
    if (fromTab != null && toTab != null) {
        val dir = tabDirection(fromTab, toTab)
        return slideInHorizontally(
            animationSpec = tween(TabDurationMs, easing = SmoothNavEasing),
            initialOffsetX = { fullWidth -> dir * (fullWidth / 12) }
        ) + fadeIn(tween(200, easing = LinearOutSlowInEasing))
    }

    if (isAuthBoundaryCross(initial, target)) {
        return fadeIn(tween(280, easing = LinearOutSlowInEasing)) +
            scaleIn(initialScale = 0.97f, animationSpec = tween(280, easing = SmoothNavEasing))
    }

    return ridaPushEnterTransition()
}

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.ridaExitTransition(): ExitTransition {
    val initial = initialState.destination.route
    val target = targetState.destination.route

    val fromTab = tabIndexOf(initial)
    val toTab = tabIndexOf(target)
    if (fromTab != null && toTab != null) {
        val dir = tabDirection(fromTab, toTab)
        return slideOutHorizontally(
            animationSpec = tween(TabDurationMs, easing = SmoothNavEasing),
            targetOffsetX = { fullWidth -> -dir * (fullWidth / 12) }
        ) + fadeOut(tween(170, easing = FastOutLinearInEasing))
    }

    if (isAuthBoundaryCross(initial, target)) {
        return fadeOut(tween(200, easing = FastOutLinearInEasing))
    }

    return ridaPushExitTransition()
}

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.ridaPopEnterTransition(): EnterTransition {
    val initial = initialState.destination.route
    val target = targetState.destination.route

    val fromTab = tabIndexOf(initial)
    val toTab = tabIndexOf(target)
    if (fromTab != null && toTab != null) {
        val dir = tabDirection(fromTab, toTab)
        return slideInHorizontally(
            animationSpec = tween(TabDurationMs, easing = SmoothNavEasing),
            initialOffsetX = { fullWidth -> dir * (fullWidth / 12) }
        ) + fadeIn(tween(200, easing = LinearOutSlowInEasing))
    }

    if (isAuthBoundaryCross(initial, target)) {
        return fadeIn(tween(260, easing = LinearOutSlowInEasing)) +
            scaleIn(initialScale = 0.97f, animationSpec = tween(260, easing = SmoothNavEasing))
    }

    return ridaSimplePopEnterTransition()
}

internal fun AnimatedContentTransitionScope<NavBackStackEntry>.ridaPopExitTransition(): ExitTransition {
    val initial = initialState.destination.route
    val target = targetState.destination.route

    val fromTab = tabIndexOf(initial)
    val toTab = tabIndexOf(target)
    if (fromTab != null && toTab != null) {
        val dir = tabDirection(fromTab, toTab)
        return slideOutHorizontally(
            animationSpec = tween(TabDurationMs, easing = SmoothNavEasing),
            targetOffsetX = { fullWidth -> -dir * (fullWidth / 12) }
        ) + fadeOut(tween(170, easing = FastOutLinearInEasing))
    }

    if (isAuthBoundaryCross(initial, target)) {
        return fadeOut(tween(190, easing = FastOutLinearInEasing))
    }

    return ridaSimplePopExitTransition()
}

internal fun ridaPushEnterTransition(): EnterTransition =
    slideInHorizontally(
        animationSpec = tween(PushDurationMs, easing = SmoothNavEasing),
        initialOffsetX = { fullWidth -> fullWidth / 3 }
    ) + fadeIn(tween(230, easing = LinearOutSlowInEasing))

internal fun ridaPushExitTransition(): ExitTransition =
    slideOutHorizontally(
        animationSpec = tween(PushDurationMs, easing = SmoothNavEasing),
        targetOffsetX = { fullWidth -> -fullWidth / 8 }
    ) + fadeOut(tween(190, easing = FastOutLinearInEasing))

internal fun ridaSimplePopEnterTransition(): EnterTransition =
    slideInHorizontally(
        animationSpec = tween(PopDurationMs, easing = SmoothNavEasing),
        initialOffsetX = { fullWidth -> -fullWidth / 8 }
    ) + fadeIn(tween(210, easing = LinearOutSlowInEasing))

internal fun ridaSimplePopExitTransition(): ExitTransition =
    slideOutHorizontally(
        animationSpec = tween(PopDurationMs, easing = SmoothNavEasing),
        targetOffsetX = { fullWidth -> fullWidth / 3 }
    ) + fadeOut(tween(170, easing = FastOutLinearInEasing))
