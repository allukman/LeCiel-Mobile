package com.leciel.design.feature.consultation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leciel.design.core.common.ui.component.AppTopBar
import com.leciel.design.core.common.ui.component.LeCielButton
import com.leciel.design.core.common.ui.component.LeCielChoiceRow
import com.leciel.design.core.common.ui.component.LeCielFilterChip
import com.leciel.design.core.common.ui.component.LeCielNotice
import com.leciel.design.core.common.ui.component.LeCielTextField
import com.leciel.design.core.common.ui.component.attr.AppTopBarAttr
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.core.data.model.request.AppointmentValidationError
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.ConsultationGraph.ConsultationRoute
import com.leciel.design.feature.consultation.R
import com.leciel.design.feature.consultation.viewmodel.ConsultationUiState
import com.leciel.design.feature.consultation.viewmodel.ConsultationViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val preferredTimeSlots = listOf(
    "Pagi (10:00–12:00)",
    "Siang (13:00–15:00)",
    "Sore (15:00–17:00)"
)

private val visitPurposes = listOf(
    "Fitting Bridal",
    "Konsultasi Custom",
    "Pilih Aksesori Sangjit",
    "Kunjungan Showroom"
)

@Composable
internal fun ConsultationRouteScreen(
    navigator: Navigator,
    args: ConsultationRoute,
    viewModel: ConsultationViewModel = hiltViewModel()
) {
    LaunchedEffect(args.productId, args.productName) {
        viewModel.applyProductContext(args.productId, args.productName)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val saved = state.submittedRequest
    if (saved != null) {
        val showroom = state.showrooms.find { it.id == saved.showroomId }
        RequestSubmittedView(
            request = saved,
            showroom = showroom,
            onDone = navigator::goBack
        )
        return
    }

    ConsultationScreen(
        state = state,
        onBack = navigator::goBack,
        onSelectShowroom = viewModel::onSelectShowroom,
        onNameChange = viewModel::onNameChange,
        onContactChange = viewModel::onContactChange,
        onPreferredDateChange = viewModel::onPreferredDateChange,
        onPreferredTimeSelect = viewModel::onPreferredTimeSelect,
        onPurposeSelect = viewModel::onPurposeSelect,
        onNotesChange = viewModel::onNotesChange,
        onConsentChange = viewModel::onConsentChange,
        onSubmit = viewModel::submit
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun ConsultationScreen(
    state: ConsultationUiState,
    onBack: () -> Unit,
    onSelectShowroom: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onContactChange: (String) -> Unit,
    onPreferredDateChange: (String?) -> Unit,
    onPreferredTimeSelect: (String) -> Unit = {},
    onPurposeSelect: (String) -> Unit = {},
    onNotesChange: (String) -> Unit,
    onConsentChange: (Boolean) -> Unit = {},
    onSubmit: () -> Unit
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val draft = state.draft

    val nameError = if (AppointmentValidationError.NAME_REQUIRED in state.errors) {
        stringResource(R.string.consult_name_error)
    } else null

    val contactError = when {
        AppointmentValidationError.CONTACT_REQUIRED in state.errors -> stringResource(R.string.consult_contact_required)
        AppointmentValidationError.CONTACT_INVALID in state.errors -> stringResource(R.string.consult_contact_invalid)
        else -> null
    }

    val showroomError = AppointmentValidationError.SHOWROOM_REQUIRED in state.errors
    val purposeError = AppointmentValidationError.PURPOSE_REQUIRED in state.errors
    val consentError = AppointmentValidationError.CONSENT_REQUIRED in state.errors

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .imePadding()
        ) {
            AppTopBar(
                topBarArgs = AppTopBarAttr.TopBarArgs(
                    title = stringResource(R.string.consult_title),
                    onClickBack = onBack
                ),
                centerTopBar = false
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = LeCielSpacing.screen,
                    end = LeCielSpacing.screen,
                    top = LeCielSpacing.sm,
                    bottom = LeCielSpacing.xl
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item(key = "intro") {
                    Text(
                        text = stringResource(R.string.consult_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                draft.productName?.takeIf(String::isNotBlank)?.let { productName ->
                    item(key = "product-ref") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.consult_product_ref_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = productName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                    }
                }

                item(key = "showroom-section") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.consult_showroom_heading),
                            style = MaterialTheme.typography.titleMedium
                        )
                        state.showrooms.forEach { showroom ->
                            LeCielChoiceRow(
                                title = showroom.city,
                                description = "${showroom.locationNote}\n${showroom.serviceHours}",
                                selected = draft.showroomId == showroom.id,
                                onClick = { if (!state.submitting) onSelectShowroom(showroom.id) }
                            )
                        }
                        if (showroomError) {
                            Text(
                                text = stringResource(R.string.consult_showroom_error),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                item(key = "purpose-section") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.consult_purpose_heading),
                            style = MaterialTheme.typography.titleMedium
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            visitPurposes.forEach { purpose ->
                                LeCielFilterChip(
                                    label = purpose,
                                    selected = draft.purpose == purpose,
                                    onClick = { if (!state.submitting) onPurposeSelect(purpose) }
                                )
                            }
                        }
                        if (purposeError) {
                            Text(
                                text = stringResource(R.string.consult_purpose_error),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                item(key = "form-section") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.consult_form_heading),
                            style = MaterialTheme.typography.titleMedium
                        )

                        LeCielTextField(
                            value = draft.customerName,
                            onValueChange = onNameChange,
                            label = stringResource(R.string.consult_name_label),
                            errorText = nameError,
                            enabled = !state.submitting,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                        )

                        LeCielTextField(
                            value = draft.contact,
                            onValueChange = onContactChange,
                            label = stringResource(R.string.consult_contact_label),
                            helperText = stringResource(R.string.consult_contact_helper),
                            errorText = contactError,
                            enabled = !state.submitting,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                        )

                        // Preferred date picker trigger
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.consult_date_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = !state.submitting, role = Role.Button) { showDatePicker = true }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = draft.preferredDate.ifBlank { stringResource(R.string.consult_date_placeholder) },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (draft.preferredDate.isNotBlank()) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (draft.preferredDate.isNotBlank()) {
                                        TextButton(onClick = { onPreferredDateChange(null) }) {
                                            Text(stringResource(R.string.consult_date_clear))
                                        }
                                    }
                                }
                            }
                        }

                        // Preferred time slots (optional)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.consult_time_heading),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                preferredTimeSlots.forEach { slot ->
                                    LeCielFilterChip(
                                        label = slot,
                                        selected = draft.preferredTime == slot,
                                        onClick = { if (!state.submitting) onPreferredTimeSelect(slot) }
                                    )
                                }
                            }
                        }

                        LeCielNotice(message = stringResource(R.string.consult_date_notice))

                        LeCielTextField(
                            value = draft.notes,
                            onValueChange = onNotesChange,
                            label = stringResource(R.string.consult_notes_label),
                            helperText = stringResource(R.string.consult_notes_helper),
                            enabled = !state.submitting,
                            singleLine = false,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !state.submitting) { onConsentChange(!draft.consentAccepted) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = draft.consentAccepted,
                                onCheckedChange = { if (!state.submitting) onConsentChange(it) }
                            )
                            Text(
                                text = stringResource(R.string.rental_consent_label),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }

                        if (consentError) {
                            Text(
                                text = stringResource(R.string.rental_consent_error),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (state.submitError) {
                            Text(
                                text = stringResource(R.string.rental_submit_error),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.background,
                shadowElevation = 6.dp
            ) {
                LeCielButton(
                    text = stringResource(R.string.consult_submit_cta),
                    onClick = onSubmit,
                    loading = state.submitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                        .padding(horizontal = LeCielSpacing.screen, vertical = 14.dp)
                        .height(54.dp)
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            onPreferredDateChange(formatPreferredDate(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.consult_date_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.consult_date_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun formatPreferredDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("id-ID")).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(millis))
}
