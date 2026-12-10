package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OperationalState
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NexusColors

fun Modifier.nexusGridBackdrop(): Modifier = this.drawBehind {
    drawRect(color = NexusColors.ObsidianBg)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(NexusColors.CyanPrimary.copy(alpha = 0.10f), Color.Transparent),
            center = Offset(size.width * 0.5f, 0f),
            radius = size.width * 0.9f
        )
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(NexusColors.SpectralBlue.copy(alpha = 0.06f), Color.Transparent),
            center = Offset(size.width * 0.88f, size.height * 0.16f),
            radius = size.width * 0.6f
        )
    )
    val step = 48.dp.toPx()
    val gridColor = Color(0x0A94A3B8)
    var x = 0f
    while (x <= size.width) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += step
    }
    var y = 0f
    while (y <= size.height) {
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
    }
}

@Composable
fun InstrumentCard(
    modifier: Modifier = Modifier,
    accentColor: Color = NexusColors.CyanPrimary,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xE00D131D),
                        Color(0xEB090D14)
                    )
                )
            )
            .border(BorderStroke(1.dp, NexusColors.BorderSubtle), shape)
            .drawBehind {
                val len = 10.dp.toPx()
                val stroke = 1.5.dp.toPx()
                val bracket = accentColor.copy(alpha = 0.65f)
                // Top-left corner bracket
                drawLine(bracket, Offset(0f, 0f), Offset(len, 0f), stroke)
                drawLine(bracket, Offset(0f, 0f), Offset(0f, len), stroke)
                // Bottom-right corner bracket
                drawLine(bracket, Offset(size.width - len, size.height), Offset(size.width, size.height), stroke)
                drawLine(bracket, Offset(size.width, size.height - len), Offset(size.width, size.height), stroke)
            }
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.42f)),
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun operationalStateColor(state: OperationalState): Color = when (state) {
    OperationalState.ERROR -> NexusColors.RoseError
    OperationalState.LEARNING -> NexusColors.AmberWarn
    OperationalState.PROCESSING -> NexusColors.CyanBright
    OperationalState.IDLE -> NexusColors.EmeraldOk
}

@Composable
fun KpiMetricCard(
    label: String,
    value: String,
    unit: String = "",
    detail: String,
    valueColor: Color = NexusColors.TextPrimary,
    modifier: Modifier = Modifier
) {
    InstrumentCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = NexusColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = value,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (unit.isNotBlank()) {
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = NexusColors.TextMuted,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.labelSmall,
            color = NexusColors.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionHeader(
    index: String,
    title: String,
    subtitle: String,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$index. ${title.uppercase()}",
                style = MaterialTheme.typography.labelMedium,
                color = NexusColors.CyanBright
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = NexusColors.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NexusColors.TextSecondary
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun NexusTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    maxLines: Int = 4,
    mono: Boolean = false,
    tag: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        placeholder = if (placeholder.isNotBlank()) {
            { Text(placeholder, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextMuted) }
        } else null,
        textStyle = if (mono) {
            MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily, color = NexusColors.TextPrimary)
        } else {
            MaterialTheme.typography.bodyMedium.copy(color = NexusColors.TextPrimary)
        },
        minLines = minLines,
        maxLines = maxLines,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NexusColors.CyanPrimary,
            unfocusedBorderColor = NexusColors.BorderStrong,
            focusedContainerColor = NexusColors.DeepSurface,
            unfocusedContainerColor = NexusColors.DeepSurface,
            focusedLabelColor = NexusColors.CyanBright,
            unfocusedLabelColor = NexusColors.TextSecondary,
            cursorColor = NexusColors.CyanBright
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .let { if (tag.isNotBlank()) it.testTag(tag) else it }
    )
}

@Composable
fun <T> NexusChipRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Surface(
                color = if (active) NexusColors.CyanPrimary.copy(alpha = 0.2f) else NexusColors.DeepSurface,
                border = BorderStroke(1.dp, if (active) NexusColors.CyanPrimary else NexusColors.BorderSubtle),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelect(value) }
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) NexusColors.CyanBright else NexusColors.TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun NexusPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    tag: String = "",
    containerColor: Color = NexusColors.CyanPrimary
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color(0xFF00181F),
            disabledContainerColor = containerColor.copy(alpha = 0.3f),
            disabledContentColor = NexusColors.TextSecondary
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .let { if (tag.isNotBlank()) it.testTag(tag) else it }
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = NexusColors.TextPrimary
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}
