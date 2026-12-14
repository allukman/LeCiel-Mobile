package com.leciel.design.feature.consultation.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.leciel.design.core.common.ui.theme.LeCielDesignTheme
import com.leciel.design.core.data.model.request.AppointmentRequestDraft
import com.leciel.design.core.data.repository.DefaultShowroomRepository
import com.leciel.design.feature.consultation.screen.ConsultationScreen
import com.leciel.design.feature.consultation.viewmodel.ConsultationUiState

@Preview(showBackground = true)
@Composable
private fun ConsultationLightPreview() {
    LeCielDesignTheme {
        ConsultationScreen(
            state = ConsultationUiState(
                showrooms = DefaultShowroomRepository().getShowrooms(),
                draft = AppointmentRequestDraft(
                    showroomId = "jakarta",
                    purpose = "Fitting Bridal",
                    productId = "dikala-dawn",
                    productName = "Di Ka La Dawn Headpiece"
                )
            ),
            onBack = {},
            onSelectShowroom = {},
            onNameChange = {},
            onContactChange = {},
            onPreferredDateChange = {},
            onNotesChange = {},
            onSubmit = {}
        )
    }
}
