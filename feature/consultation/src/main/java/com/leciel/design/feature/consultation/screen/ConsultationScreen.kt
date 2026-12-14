package com.leciel.design.feature.consultation.screen

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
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
import com.leciel.design.core.common.ui.component.LeCielNotice
import com.leciel.design.core.common.ui.component.LeCielTextField
import com.leciel.design.core.common.ui.component.attr.AppTopBarAttr
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.core.data.model.consultation.ConsultationValidationError
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.ConsultationGraph.ConsultationRoute
import com.leciel.design.feature.consultation.R
import com.leciel.design.feature.consultation.viewmodel.ConsultationSubmission
import com.leciel.design.feature.consultation.viewmodel.ConsultationUiState
import com.leciel.design.feature.consultation.viewmodel.ConsultationViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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
    val context = LocalContext.current
    var fallbackSubmission by rememberSaveable { mutableStateOf<Pair<String, String>?>(null) }

    ConsultationScreen(
        state = state,
        onBack = navigator::goBack,
        onSelectShowroom = viewModel::onSelectShowroom,
        onNameChange = viewModel::onNameChange,
        onContactChange = viewModel::onContactChange,
        onPreferredDateChange = viewModel::onPreferredDateChange,
        onNotesChange = viewModel::onNotesChange,
        onSubmit = {
            val submission = viewModel.prepareSubmission() ?: return@ConsultationScreen
            launchWhatsAppOrFallback(
                context = context,
                submission = submission,
                onFallback = { fallbackSubmission = submission.message to submission.showroom.officialLink }
            )
        }
    )

    fallbackSubmission?.let { (message, officialLink) ->
        ConsultationFallbackDialog(
            message = message,
            officialLink = officialLink,
            onDismiss = { fallbackSubmission = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ConsultationScreen(
    state: ConsultationUiState,
    onBack: () -> Unit,
    onSelectShowroom: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onContactChange: (String) -> Unit,
    onPreferredDateChange: (String?) -> Unit,
    onNotesChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val draft = state.draft

    val nameError = if (ConsultationValidationError.NAME_REQUIRED in state.errors) {
        stringResource(R.string.consult_name_error)
    } else null

    val contactError = when {
        ConsultationValidationError.CONTACT_REQUIRED in state.errors -> stringResource(R.string.consult_contact_required)
        ConsultationValidationError.CONTACT_INVALID in state.errors -> stringResource(R.string.consult_contact_invalid)
        else -> null
    }

    val showroomError = ConsultationValidationError.SHOWROOM_REQUIRED in state.errors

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
                                onClick = { onSelectShowroom(showroom.id) }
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
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                        )

                        LeCielTextField(
                            value = draft.contact,
                            onValueChange = onContactChange,
                            label = stringResource(R.string.consult_contact_label),
                            helperText = stringResource(R.string.consult_contact_helper),
                            errorText = contactError,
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
                                    .clickable(role = Role.Button) { showDatePicker = true }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = draft.preferredDate ?: stringResource(R.string.consult_date_placeholder),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (draft.preferredDate != null) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (draft.preferredDate != null) {
                                        TextButton(onClick = { onPreferredDateChange(null) }) {
                                            Text(stringResource(R.string.consult_date_clear))
                                        }
                                    }
                                }
                            }
                        }

                        LeCielNotice(message = stringResource(R.string.consult_date_notice))

                        LeCielTextField(
                            value = draft.notes,
                            onValueChange = onNotesChange,
                            label = stringResource(R.string.consult_notes_label),
                            helperText = stringResource(R.string.consult_notes_helper),
                            singleLine = false,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                        )
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.background,
                shadowElevation = 6.dp
            ) {
                LeCielButton(
                    text = stringResource(R.string.consult_cta),
                    onClick = onSubmit,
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

@Composable
private fun ConsultationFallbackDialog(
    message: String,
    officialLink: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val copiedToast = stringResource(R.string.consult_copied_toast)
    val noBrowserToast = stringResource(R.string.consult_no_browser_toast)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.consult_fallback_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.consult_fallback_body),
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    copyText(context, message)
                    Toast.makeText(context, copiedToast, Toast.LENGTH_SHORT).show()
                }
            ) {
                Text(stringResource(R.string.consult_copy_message))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = {
                        openExternalLink(context, officialLink, noBrowserToast)
                    }
                ) {
                    Text(stringResource(R.string.consult_open_official))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.consult_close))
                }
            }
        }
    )
}

private fun launchWhatsAppOrFallback(
    context: Context,
    submission: ConsultationSubmission,
    onFallback: () -> Unit
) {
    val uri = submission.whatsAppUri
    if (uri == null) {
        onFallback()
        return
    }
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onFallback()
    }
}

private fun copyText(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("Konsultasi Le Ciel Design", text))
}

private fun openExternalLink(context: Context, url: String, errorToast: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, errorToast, Toast.LENGTH_SHORT).show()
    }
}

private fun formatPreferredDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(millis))
}
