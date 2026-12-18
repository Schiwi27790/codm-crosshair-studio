package com.codmcrosshair.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codmcrosshair.app.model.CrosshairConfig
import com.codmcrosshair.app.model.CrosshairPreset
import com.codmcrosshair.app.model.CrosshairShape
import com.codmcrosshair.app.model.Palette
import com.codmcrosshair.app.model.Presets
import com.codmcrosshair.app.overlay.CrosshairRenderer
import com.codmcrosshair.app.ui.components.CrosshairPreview
import com.codmcrosshair.app.ui.components.GlassCard
import com.codmcrosshair.app.ui.components.OverlayToggleButton
import com.codmcrosshair.app.ui.components.SectionLabel
import com.codmcrosshair.app.ui.components.TagPill
import com.codmcrosshair.app.ui.components.categoryColor
import com.codmcrosshair.app.ui.components.dpText
import com.codmcrosshair.app.ui.theme.Amber
import com.codmcrosshair.app.ui.theme.Cyan
import com.codmcrosshair.app.ui.theme.Panel
import com.codmcrosshair.app.ui.theme.PanelHigh
import com.codmcrosshair.app.ui.theme.Stroke
import com.codmcrosshair.app.ui.theme.StrokeBright
import com.codmcrosshair.app.ui.theme.Success
import com.codmcrosshair.app.ui.theme.TextMuted
import com.codmcrosshair.app.ui.theme.TextPrimary
import com.codmcrosshair.app.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    config: CrosshairConfig,
    activePreset: String?,
    running: Boolean,
    overlayGranted: Boolean,
    onToggle: () -> Unit,
    onApplyPreset: (CrosshairPreset) -> Unit,
    onOpenStudio: () -> Unit,
    onOpenGuide: () -> Unit
) {
    val preset = Presets.byId(activePreset)
    val currentName = preset?.name ?: "Custom Build"
    val currentSubtitle = if (preset != null) {
        "${preset.category} · ${preset.tagline}"
    } else {
        "${config.shape.label} · ${Palette.nameOf(config.color)}"
    }
    val hint = when {
        running -> "Live. Leave the app and it appears over CODM Garena — use Hide or Stop from the notification shade anytime."
        !overlayGranted -> "Android needs the “Display over other apps” permission first. Tap Start and we'll take you to the switch."
        else -> "Ready to go. Start places the crosshair on top of CODM Garena with every tap passing through."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(10.dp))

        // Brand header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrandMark()
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "CROSSHAIR STUDIO",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.1.sp
                )
                Text(
                    text = "CODM Garena companion",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            StatusBadge(running = running)
        }

        Spacer(Modifier.height(16.dp))

        // Hero preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(268.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Stroke, RoundedCornerShape(24.dp))
        ) {
            CrosshairPreview(
                config = config,
                modifier = Modifier.matchParentSize(),
                previewScale = 1.1f,
                rounded = 0.dp
            )
            PreviewChip(
                text = if (running) "LIVE OVERLAY" else "PREVIEW",
                dotColor = if (running) Success else Cyan,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Text(
                    text = currentName,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = currentSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD4E0F2),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        OverlayToggleButton(running = running, onClick = onToggle)

        Spacer(Modifier.height(10.dp))
        Text(
            text = hint,
            style = MaterialTheme.typography.bodySmall,
            color = if (!running && !overlayGranted) Amber else TextSecondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(Modifier.height(18.dp))

        // Current loadout
        GlassCard(padding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    SectionLabel("CURRENT LOADOUT")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = currentName,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(
                    onClick = onOpenStudio,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = Cyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Tune", color = Cyan, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile("SHAPE", config.shape.label, Modifier.weight(1f))
                StatTile("COLOR", Palette.nameOf(config.color), Modifier.weight(1f))
                StatTile("SIZE", "${dpText(config.size)} dp", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile("THICKNESS", "${dpText(config.thickness)} dp", Modifier.weight(1f))
                StatTile("GAP", "${dpText(config.gap)} dp", Modifier.weight(1f))
                StatTile("DOT", "${dpText(config.dotSize)} dp", Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(20.dp))

        // Recommended presets
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel("RECOMMENDED FOR CODM", Modifier.weight(1f))
            Text(
                text = "Tap to equip",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(Presets.recommended(), key = { it.id }) { item ->
                RecommendedPresetCard(
                    preset = item,
                    applied = activePreset == item.id,
                    onClick = { onApplyPreset(item) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = "First time here? Open the Guide tab for the three-step setup and honest notes about how overlays behave in games.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        Spacer(Modifier.height(12.dp))
        TextButton(
            onClick = onOpenGuide,
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)
        ) {
            Text(
                text = "Read the quick start guide →",
                style = MaterialTheme.typography.labelLarge,
                color = Cyan
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun BrandMark() {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(PanelHigh)
            .border(1.dp, StrokeBright, RoundedCornerShape(13.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(26.dp)) {
            drawIntoCanvas { canvas ->
                CrosshairRenderer.draw(
                    canvas = canvas.nativeCanvas,
                    cx = size.width / 2f,
                    cy = size.height / 2f,
                    config = CrosshairConfig(
                        shape = CrosshairShape.CROSS_DOT,
                        color = 0xFF35E0FF.toInt(),
                        size = 8f,
                        thickness = 2.2f,
                        gap = 3f,
                        dotSize = 2.2f,
                        outline = true
                    ),
                    unit = 1.dp.toPx()
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(running: Boolean) {
    val color = if (running) Success else TextMuted
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.35f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (running) Success else TextMuted)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = if (running) "ON" else "OFF",
            style = MaterialTheme.typography.labelMedium,
            color = if (running) Success else TextSecondary,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun PreviewChip(text: String, dotColor: Color, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(Color(0xB3060C16))
            .border(1.dp, Color(0x33FFFFFF), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(PanelHigh)
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            letterSpacing = 0.5.sp
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RecommendedPresetCard(
    preset: CrosshairPreset,
    applied: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .width(158.dp)
            .clip(shape)
            .background(Panel)
            .border(1.dp, if (applied) Cyan else Stroke, shape)
            .clickable(onClick = onClick)
    ) {
        CrosshairPreview(
            config = preset.config,
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp),
            previewScale = 0.72f,
            rounded = 0.dp
        )
        Column(Modifier.padding(10.dp)) {
            Text(
                text = preset.name,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(7.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TagPill(text = preset.category, color = categoryColor(preset.category))
                Spacer(Modifier.weight(1f))
                if (applied) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Equipped",
                        tint = Cyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
