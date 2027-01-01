package com.example.habisin.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.habisin.data.session.SessionEvents
import com.example.habisin.data.session.SessionStore

@Composable
fun HabisinNavHost() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val startDestination =
        remember {
            if (SessionStore(context).isLoggedIn()) Routes.HOME else Routes.LOGIN
        }

    LaunchedEffect(navController) {
        SessionEvents.expired.collect {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(animationSpec = tween(180)) },
        exitTransition = { fadeOut(animationSpec = tween(150)) },
        popEnterTransition = { fadeIn(animationSpec = tween(180)) },
        popExitTransition = { fadeOut(animationSpec = tween(150)) },
    ) {
        appDestinations.forEach { destination ->
            composable(
                route = destination.route,
                arguments = destination.arguments,
            ) { entry ->
                destination.content(navController, entry.arguments)
            }
        }
    }
}
