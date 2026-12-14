package com.leciel.design.feature.consultation.screen

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leciel.design.core.common.ui.component.LeCielButton
import com.leciel.design.core.common.ui.component.LeCielButtonStyle
import com.leciel.design.core.common.ui.component.LeCielNotice
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.core.data.model.consultation.ConsultationFormatter
import com.leciel.design.core.data.model.consultation.Showroom
import com.leciel.design.core.data.model.request.CustomerRequest
import com.leciel.design.core.data.model.request.RequestFormatter
import com.leciel.design.core.data.model.request.RequestType
import com.leciel.design.core.data.repository.DefaultShowroomRepository
import com.leciel.design.feature.consultation.R

/**
 * Shared Hybrid Confirmation View (PRD F-07, F-08, F-09):
 * Shown ONLY after backend/storage confirms the request is saved.
 * Displays the reference code, clear non-confirmation disclaimer, and optional WhatsApp handoff.
 */
@Composable
internal fun RequestSubmittedView(
    request: CustomerRequest,
    showroom: Showroom?,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val refCopiedToast = stringResource(R.string.submitted_ref_copied_toast)
    val msgCopiedToast = stringResource(R.string.consult_copied_toast)
    val noBrowserToast = stringResource(R.string.consult_no_browser_toast)
    var showWhatsAppFallback by rememberSaveable { mutableStateOf(false) }

    val hybridMessage = RequestFormatter.buildHybridWhatsAppMessage(request)
    val officialLink = showroom?.officialLink ?: DefaultShowroomRepository.OFFICIAL_LINKTREE
    val whatsAppUri = ConsultationFormatter.buildWhatsAppUri(showroom?.whatsappNumber, hybridMessage)

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(LeCielSpacing.screen),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item(key = "header") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.submitted_status_pending),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Text(
                            text = stringResource(
                                if (request.type == RequestType.RENTAL) R.string.submitted_rental_title
                                else R.string.submitted_appointment_title
                            ),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }

                item(key = "ref-card") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(R.string.submitted_ref_label),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = request.referenceCode,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        copyToClipboard(context, request.referenceCode)
                                        Toast.makeText(context, refCopiedToast, Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Text(stringResource(R.string.submitted_copy_ref))
                                }
                            }

                            request.productName?.let { product ->
                                Text(
                                    text = "${stringResource(R.string.rental_product_label)}: $product",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            request.eventDate?.let { date ->
                                val label = if (request.type == RequestType.RENTAL) {
                                    stringResource(R.string.rental_event_date_label)
                                } else {
                                    stringResource(R.string.consult_date_label)
                                }
                                Text(
                                    text = "$label: $date",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            request.preferredTime?.let { time ->
                                Text(
                                    text = "Waktu preferensi: $time",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            request.purpose?.let { purpose ->
                                Text(
                                    text = "Tujuan: $purpose",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            request.showroomCity?.let { city ->
                                Text(
                                    text = "Showroom: $city",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item(key = "disclaimers") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LeCielNotice(message = stringResource(R.string.rental_disclaimer_notice))
                        LeCielNotice(
                            message = stringResource(
                                if (request.userId != null) R.string.submitted_signed_in_hint
                                else R.string.submitted_guest_hint
                            )
                        )
                    }
                }
            }

            Surface(color = MaterialTheme.colorScheme.background, shadowElevation = 6.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                        .padding(horizontal = LeCielSpacing.screen, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LeCielButton(
                        text = stringResource(R.string.submitted_whatsapp_cta),
                        onClick = {
                            if (whatsAppUri != null) {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(whatsAppUri)))
                                } catch (_: ActivityNotFoundException) {
                                    showWhatsAppFallback = true
                                }
                            } else {
                                showWhatsAppFallback = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    )
                    LeCielButton(
                        text = stringResource(R.string.submitted_done_cta),
                        onClick = onDone,
                        modifier = Modifier.fillMaxWidth(),
                        style = LeCielButtonStyle.Secondary
                    )
                }
            }
        }
    }

    if (showWhatsAppFallback) {
        AlertDialog(
            onDismissRequest = { showWhatsAppFallback = false },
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
                            text = hybridMessage,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        copyToClipboard(context, hybridMessage)
                        Toast.makeText(context, msgCopiedToast, Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text(stringResource(R.string.consult_copy_message))
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(officialLink)))
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(context, noBrowserToast, Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text(stringResource(R.string.consult_open_official))
                    }
                    TextButton(onClick = { showWhatsAppFallback = false }) {
                        Text(stringResource(R.string.consult_close))
                    }
                }
            }
        )
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("Le Ciel Design", text))
}
