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
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leciel.design.core.common.ui.component.AppTopBar
import com.leciel.design.core.common.ui.component.LeCielButton
import com.leciel.design.core.common.ui.component.LeCielLoadingState
import com.leciel.design.core.common.ui.component.LeCielMessageState
import com.leciel.design.core.common.ui.component.LeCielNotice
import com.leciel.design.core.common.ui.component.attr.AppTopBarAttr
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.core.data.model.consultation.ConsultationFormatter
import com.leciel.design.core.data.model.request.RequestFormatter
import com.leciel.design.core.data.model.request.RequestStatus
import com.leciel.design.core.data.model.request.RequestType
import com.leciel.design.core.data.repository.DefaultShowroomRepository
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.ConsultationGraph.RequestDetailRoute
import com.leciel.design.feature.consultation.R
import com.leciel.design.feature.consultation.viewmodel.RequestDetailUiState
import com.leciel.design.feature.consultation.viewmodel.RequestDetailViewModel

@Composable
internal fun RequestDetailRouteScreen(
    navigator: Navigator,
    args: RequestDetailRoute,
    viewModel: RequestDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(args.requestId) {
        viewModel.load(args.requestId)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    RequestDetailScreen(state = state, onBack = navigator::goBack)
}

@Composable
internal fun RequestDetailScreen(
    state: RequestDetailUiState,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val refCopiedToast = stringResource(R.string.submitted_ref_copied_toast)
    val msgCopiedToast = stringResource(R.string.consult_copied_toast)
    val noBrowserToast = stringResource(R.string.consult_no_browser_toast)
    var showWhatsAppFallback by rememberSaveable { mutableStateOf(false) }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        ) {
            AppTopBar(
                topBarArgs = AppTopBarAttr.TopBarArgs(
                    title = stringResource(R.string.request_detail_title),
                    onClickBack = onBack
                ),
                centerTopBar = false
            )

            when {
                state.loading -> {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LeCielLoadingState()
                    }
                }
                !state.isSignedIn -> {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LeCielMessageState(
                            title = stringResource(R.string.my_requests_login_required_title),
                            message = stringResource(R.string.my_requests_login_required_body),
                            actionLabel = stringResource(R.string.my_requests_back),
                            onAction = onBack
                        )
                    }
                }
                state.request == null -> {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LeCielMessageState(
                            title = stringResource(R.string.request_detail_not_found_title),
                            message = stringResource(R.string.request_detail_not_found_body),
                            actionLabel = stringResource(R.string.my_requests_back),
                            onAction = onBack
                        )
                    }
                }
                else -> {
                    val request = state.request
                    val hybridMessage = RequestFormatter.buildHybridWhatsAppMessage(request)
                    val officialLink = state.showroom?.officialLink ?: DefaultShowroomRepository.OFFICIAL_LINKTREE
                    val whatsAppUri = ConsultationFormatter.buildWhatsAppUri(state.showroom?.whatsappNumber, hybridMessage)

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(LeCielSpacing.screen),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item(key = "ref-header") {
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
                                        RequestStatusBadge(status = request.status)
                                        TextButton(
                                            onClick = {
                                                copyDetailText(context, request.referenceCode)
                                                Toast.makeText(context, refCopiedToast, Toast.LENGTH_SHORT).show()
                                            }
                                        ) {
                                            Text(stringResource(R.string.submitted_copy_ref))
                                        }
                                    }
                                    Text(
                                        text = request.referenceCode,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${stringResource(R.string.request_detail_submitted_at)}: ${formatTimestamp(request.createdAt)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        item(key = "details-card") {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    DetailKeyValueRow(
                                        label = stringResource(R.string.request_detail_type),
                                        value = if (request.type == RequestType.RENTAL) {
                                            stringResource(R.string.my_requests_filter_rental)
                                        } else {
                                            stringResource(R.string.my_requests_filter_appointment)
                                        }
                                    )
                                    request.productName?.let {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        DetailKeyValueRow(stringResource(R.string.rental_product_label), it)
                                    }
                                    request.showroomCity?.let {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        DetailKeyValueRow(stringResource(R.string.request_detail_showroom), it)
                                    }
                                    request.eventDate?.let {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        val label = if (request.type == RequestType.RENTAL) {
                                            stringResource(R.string.rental_event_date_label)
                                        } else {
                                            stringResource(R.string.consult_date_label)
                                        }
                                        DetailKeyValueRow(label, it)
                                    }
                                    request.eventType?.let {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        DetailKeyValueRow(stringResource(R.string.request_detail_event_type), it)
                                    }
                                    request.purpose?.let {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        DetailKeyValueRow(stringResource(R.string.request_detail_purpose), it)
                                    }
                                    request.preferredTime?.let {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        DetailKeyValueRow(stringResource(R.string.request_detail_time), it)
                                    }
                                    if (request.notes.isNotBlank()) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        DetailKeyValueRow(stringResource(R.string.request_detail_notes), request.notes)
                                    }
                                }
                            }
                        }

                        if (request.status == RequestStatus.PENDING) {
                            item(key = "pending-notice") {
                                LeCielNotice(message = stringResource(R.string.rental_disclaimer_notice))
                            }
                        }
                    }

                    Surface(color = MaterialTheme.colorScheme.background, shadowElevation = 6.dp) {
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
                                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                                .padding(horizontal = LeCielSpacing.screen, vertical = 14.dp)
                                .height(54.dp)
                        )
                    }

                    if (showWhatsAppFallback) {
                        AlertDialog(
                            onDismissRequest = { showWhatsAppFallback = false },
                            title = { Text(stringResource(R.string.consult_fallback_title)) },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(stringResource(R.string.consult_fallback_body), style = MaterialTheme.typography.bodyMedium)
                                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                        Text(hybridMessage, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    copyDetailText(context, hybridMessage)
                                    Toast.makeText(context, msgCopiedToast, Toast.LENGTH_SHORT).show()
                                }) {
                                    Text(stringResource(R.string.consult_copy_message))
                                }
                            },
                            dismissButton = {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(officialLink)))
                                        } catch (_: ActivityNotFoundException) {
                                            Toast.makeText(context, noBrowserToast, Toast.LENGTH_SHORT).show()
                                        }
                                    }) {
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
            }
        }
    }
}

@Composable
private fun DetailKeyValueRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

private fun copyDetailText(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("Le Ciel Design", text))
}
