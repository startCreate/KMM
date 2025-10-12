package com.example.kmm.shared.presentation.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

enum class ScreenType {
    Onboarding,
    GameList,
    Settings
}

@Composable
fun rememberResponsiveColumns(screenType: ScreenType): Int {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current

    val widthDp = with(density) { windowInfo.containerSize.width.toDp() }

    return when (screenType) {
        ScreenType.Onboarding, ScreenType.Settings -> {
            when {
                widthDp > 800.dp -> 3
                else -> 2
            }
        }

        ScreenType.GameList -> {
            when {
                widthDp > 800.dp -> 2
                else -> 1
            }
        }
    }
}
