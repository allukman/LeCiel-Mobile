package com.leciel.design.feature.info.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leciel.design.core.common.base.BaseScreen
import androidx.compose.ui.text.style.TextAlign.Companion.Center as TextAlignCenter

@Composable
internal fun InfoLandingScreen() {
    BaseScreen(showDefaultTopBar = false) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Center
        ) {
            Text(
                text = "Le Ciel Design",
                textAlign = TextAlignCenter,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}