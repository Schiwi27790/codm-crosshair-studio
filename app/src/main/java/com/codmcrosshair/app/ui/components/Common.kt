package com.codmcrosshair.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codmcrosshair.app.model.Presets
import com.codmcrosshair.app.ui.theme.Amber
import com.codmcrosshair.app.ui.theme.Cyan
import com.codmcrosshair.app.ui.theme.CyanSoft
import com.codmcrosshair.app.ui.theme.Danger
import com.codmcrosshair.app.ui.theme.Lime
import com.codmcrosshair.app.ui.theme.LocalLiquidGlass
import com.codmcrosshair.app.ui.theme.Panel
import com.codmcrosshair.app.ui.theme.PanelHigh
import com.codmcrosshair.app.ui.theme.Pink
import com.codmcrosshair.app.ui.theme.Stroke
import com.codmcrosshair.app.ui.theme.StrokeBright
import com.codmcrosshair.app.ui.theme.TextPrimary
import com.codmcrosshair.app.ui.theme.TextSecondary
import com.codmcrosshair.app.ui.theme.liquidGlassSurface
import java.util.Locale
import kotlin.math.roundToInt

fun categoryColor(category: String): Color = when (category) {
    Presets.CATEGORY_MP -> Cyan
    Presets.CATEGORY_BR -> Lime
    Presets.CATEGORY_SNIPER -> Amber
    Presets.CATEGORY_STYLE -> Pink
    else -> Cyan
}

/** Formats a dp value without a trailing ".0" so labels stay tidy. */
fun dpText(value: Float): String {
    val rounded = (value * 10f).roundToInt() / 10f
    return if (rounded == rounded.toInt().toFloat()) {
        rounded.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", rounded)
    }
}

fun signedDpText(value: Float): String {
    val rounded = (value * 10f).roundToInt() / 10f
    val body = dpText(value)
    return when {
        rounded > 0f -> "+$body dp"
        rounded < 0f -> "$body dp"
        else -> "0 dp"
    }
}

@Composable
fun ScreenHeader(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = shape)
            .padding(padding),
        content = content
    )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
        modifier = modifier
    )
}

@Composable
fun TagPill(text: String, color: Color, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(50)
    val glass = LocalLiquidGlass.current
    val fill = if (glass) {
        Brush.verticalGradient(listOf(color.copy(alpha = 0.28f), color.copy(alpha = 0.12f)))
    } else {
        Brush.verticalGradient(listOf(color.copy(alpha = 0.14f), color.copy(alpha = 0.14f)))
    }
    val borderModifier = if (glass) {
        Modifier.border(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.55f), color.copy(alpha = 0.55f), Color.White.copy(alpha = 0.22f))
            ),
            shape = shape
        )
    } else {
        Modifier.border(1.dp, color.copy(alpha = 0.32f), shape)
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .then(borderModifier)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
    }
}

@Composable
fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    step: Float,
    valueLabel: String,
    modifier: Modifier = Modifier,
    accent: Color = Cyan,
    onChange: (Float) -> Unit
) {
    val glass = LocalLiquidGlass.current
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = { raw ->
                val snapped = ((raw - range.start) / step).roundToInt() * step + range.start
                onChange(snapped.coerceIn(range.start, range.endInclusive))
            },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = if (glass) Color(0x40FFFFFF) else PanelHigh,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit
) {
    val glass = LocalLiquidGlass.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF031C24),
                checkedTrackColor = Cyan,
                checkedBorderColor = Cyan,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = if (glass) Color(0x33FFFFFF) else PanelHigh,
                uncheckedBorderColor = if (glass) Color(0x66FFFFFF) else StrokeBright
            )
        )
    }
}

@Composable
fun OverlayToggleButton(
    running: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    val background = if (running) {
        Brush.horizontalGradient(listOf(Color(0xFF3A1422), Color(0xFF2A0F19)))
    } else {
        Brush.horizontalGradient(listOf(Cyan, CyanSoft))
    }
    val contentColor = if (running) Color(0xFFFFB3C0) else Color(0xFF031C24)
    val glass = LocalLiquidGlass.current
    val sheen = if (glass) {
        Brush.verticalGradient(
            listOf(Color(0x42FFFFFF), Color(0x08FFFFFF), Color(0x1A000000))
        )
    } else {
        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    }
    val borderModifier = if (glass) {
        Modifier.border(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.80f),
                    if (running) Danger.copy(alpha = 0.60f) else Color.White.copy(alpha = 0.30f),
                    Cyan.copy(alpha = 0.45f)
                )
            ),
            shape = shape
        )
    } else {
        Modifier.border(
            width = 1.dp,
            color = if (running) Danger.copy(alpha = 0.5f) else Color(0x5535E0FF),
            shape = shape
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(shape)
            .background(background)
            .background(sheen)
            .then(borderModifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (running) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (running) "Stop Crosshair" else "Start Crosshair",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor
            )
        }
    }
}
