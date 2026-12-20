package com.anamoldive.app.ui

import androidx.compose.runtime.*
import com.anamoldive.app.ui.screens.*

enum class Screen { SignIn, Onboarding, Home, Settings, History }

@Composable
fun AnamolDiveAppUI() {
    var screen by remember { mutableStateOf(Screen.SignIn) }
    var signedIn by remember { mutableStateOf(false) }
    var onboarded by remember { mutableStateOf(false) }
    var goal by remember { mutableStateOf("") }

    when {
        !signedIn -> SignInScreen(onSignedIn = { signedIn = true; screen = Screen.Onboarding })
        !onboarded -> OnboardingScreen(onDone = { onboarded = true; screen = Screen.Home })
        screen == Screen.Home -> HomeScreen(
            goal = goal,
            onGoalChange = { goal = it },
            onOpenSettings = { screen = Screen.Settings },
            onOpenHistory = { screen = Screen.History }
        )
        screen == Screen.Settings -> SettingsScreen(onBack = { screen = Screen.Home }, onSignOut = {
            signedIn = false; onboarded = false; screen = Screen.SignIn
        })
        screen == Screen.History -> HistoryScreen(onBack = { screen = Screen.Home }, onRerun = { g ->
            goal = g; screen = Screen.Home
        })
    }
}
