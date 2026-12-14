package com.leciel.design.core.common.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.leciel.design.core.common.ui.theme.LeCielSpacing

enum class LeCielButtonStyle { Primary, Secondary, Text }

@Composable
fun LeCielButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: LeCielButtonStyle = LeCielButtonStyle.Primary,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val content: @Composable RowScope.() -> Unit = {
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp), color = LocalContentColor.current, strokeWidth = 2.dp)
            Spacer(Modifier.width(LeCielSpacing.sm))
        }
        Text(text)
    }
    val target = modifier.heightIn(min = LeCielSpacing.touchTarget)
    val pillShape = androidx.compose.foundation.shape.RoundedCornerShape(50)
    when (style) {
        LeCielButtonStyle.Primary -> Button(onClick, target, enabled = enabled && !loading, shape = pillShape, content = content)
        LeCielButtonStyle.Secondary -> OutlinedButton(onClick, target, enabled = enabled && !loading, shape = pillShape, content = content)
        LeCielButtonStyle.Text -> TextButton(onClick, target, enabled = enabled && !loading, shape = pillShape, content = content)
    }
}

@Composable
fun LeCielTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(), label = { Text(label) },
        enabled = enabled, singleLine = singleLine, isError = errorText != null,
        keyboardOptions = keyboardOptions,
        supportingText = (errorText ?: helperText)?.let { message -> { Text(message) } },
        shape = MaterialTheme.shapes.small
    )
}

@Composable
fun LeCielSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Cari produk",
    clearLabel: String = "Hapus"
) {
    OutlinedTextField(
        value = query, onValueChange = onQueryChange, modifier = modifier.fillMaxWidth(),
        placeholder = { Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        singleLine = true,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary
        ),
        trailingIcon = if (query.isNotEmpty()) {
            { TextButton(onClick = { onQueryChange("") }) { Text(clearLabel) } }
        } else null
    )
}

@Composable
fun LeCielFilterChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = modifier.heightIn(min = 42.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            labelColor = MaterialTheme.colorScheme.onSurface
        ),
        border = null
    )
}

/** Exclusive choice for showroom or sort options. State and validation belong to the feature. */
@Composable
fun LeCielChoiceRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null
) {
    Surface(
        selected = selected, onClick = onClick,
        modifier = modifier.fillMaxWidth().semantics { role = Role.RadioButton },
        shape = MaterialTheme.shapes.small,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(Modifier.padding(LeCielSpacing.md), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            RadioButton(selected, onClick = null)
            Spacer(Modifier.width(LeCielSpacing.md))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                description?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            }
        }
    }
}
