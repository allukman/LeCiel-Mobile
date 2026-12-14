package com.leciel.design.feature.info.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.leciel.design.core.common.ui.theme.LeCielDesignTheme
import com.leciel.design.core.data.repository.DefaultShowroomRepository
import com.leciel.design.feature.info.screen.InfoLandingScreen
import com.leciel.design.feature.info.viewmodel.InfoUiState

@Preview(showBackground = true)
@Composable
private fun InfoLightPreview() {
    LeCielDesignTheme {
        InfoLandingScreen(
            state = InfoUiState(showrooms = DefaultShowroomRepository().getShowrooms()),
            versionName = "0.0.1"
        )
    }
}
