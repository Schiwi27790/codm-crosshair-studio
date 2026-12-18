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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codmcrosshair.app.BuildConfig
import com.codmcrosshair.app.data.UpdateInfo
import com.codmcrosshair.app.data.UpdateState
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
import com.codmcrosshair.app.ui.components.ToggleRow
import com.codmcrosshair.app.ui.components.categoryColor
import com.codmcrosshair.app.ui.components.dpText
import com.codmcrosshair.app.ui.theme.Amber
import com.codmcrosshair.app.ui.theme.Cyan
import com.codmcrosshair.app.ui.theme.LocalLiquidGlass
import com.codmcrosshair.app.ui.theme.Panel
import com.codmcrosshair.app.ui.theme.PanelHigh
import com.codmcrosshair.app.ui.theme.Stroke
import com.codmcrosshair.app.ui.theme.StrokeBright
import com.codmcrosshair.app.ui.theme.Success
import com.codmcrosshair.app.ui.theme.TextMuted
import com.codmcrosshair.app.ui.theme.TextPrimary
import com.codmcrosshair.app.ui.theme.TextSecondary
import com.codmcrosshair.app.ui.theme.liquidGlassSurface

@Composable
fun HomeScreen(
    config: CrosshairConfig,
    activePreset: String?,
    running: Boolean,
    overlayGranted: Boolean,
    onToggle: () -> Unit,
    onApplyPreset: (CrosshairPreset) -> Unit,
    onOpenStudio: () -> Unit,
    onOpenGuide: () -> Unit,
    onToggleLiquidGlass: () -> Unit,
    updateState: UpdateState,
    autoUpdate: Boolean,
    downloadEnqueued: Boolean,
    onAutoUpdateChange: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: (UpdateInfo) -> Unit,
    onOpenRelease: (String) -> Unit
) {
    val glass = LocalLiquidGlass.current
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
        val heroShape = RoundedCornerShape(24.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(268.dp)
                .clip(heroShape)
                .then(
                    if (glass) {
                        Modifier.border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.80f),
                                    Cyan.copy(alpha = 0.55f),
                                    Color.White.copy(alpha = 0.28f)
                                )
                            ),
                            shape = heroShape
                        )
                    } else {
                        Modifier.border(1.dp, Stroke, heroShape)
                    }
                )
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
            LiquidGlassTogglePill(
                enabled = glass,
                onClick = onToggleLiquidGlass,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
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

        UpdateCard(
            updateState = updateState,
            autoUpdate = autoUpdate,
            downloadEnqueued = downloadEnqueued,
            onAutoUpdateChange = onAutoUpdateChange,
            onCheckUpdates = onCheckUpdates,
            onDownloadUpdate = onDownloadUpdate,
            onOpenRelease = onOpenRelease
        )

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
    val markShape = RoundedCornerShape(13.dp)
    Box(
        modifier = Modifier
            .size(40.dp)
            .liquidGlassSurface(
                shape = markShape,
                tint = PanelHigh,
                fallbackBorder = StrokeBright,
                baseAlpha = 0.92f
            ),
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
private fun LiquidGlassTogglePill(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    val fill = if (enabled) {
        Brush.horizontalGradient(listOf(Color(0xE035E0FF), Color(0xE057F2C6)))
    } else {
        Brush.horizontalGradient(listOf(Color(0x99101A2B), Color(0x99101A2B)))
    }
    val content = if (enabled) Color(0xFF031C24) else Color.White
    Row(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .border(1.dp, if (enabled) Color(0xAAFFFFFF) else Color(0x44FFFFFF), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = if (enabled) "Turn off Liquid Glass UI" else "Turn on Liquid Glass UI",
            tint = content,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = "Liquid Glass",
            style = MaterialTheme.typography.labelSmall,
            color = content,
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
            .liquidGlassSurface(
                shape = RoundedCornerShape(12.dp),
                tint = PanelHigh,
                fallbackBorder = PanelHigh,
                baseAlpha = 0.80f
            )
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
private fun UpdateCard(
    updateState: UpdateState,
    autoUpdate: Boolean,
    downloadEnqueued: Boolean,
    onAutoUpdateChange: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: (UpdateInfo) -> Unit,
    onOpenRelease: (String) -> Unit
) {
    GlassCard(padding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                SectionLabel("APP UPDATES")
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Installed v${BuildConfig.VERSION_NAME} · build ${BuildConfig.VERSION_CODE}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            if (updateState is UpdateState.Available) {
                TagPill(text = "NEW", color = Success)
            }
        }
        Spacer(Modifier.height(8.dp))
        ToggleRow(
            title = "Auto-check on launch",
            subtitle = "Looks for a newer GitHub release when the app opens. Internet is used only for updates.",
            checked = autoUpdate,
            onCheckedChange = onAutoUpdateChange
        )
        Spacer(Modifier.height(4.dp))
        when (updateState) {
            UpdateState.Idle -> {
                UpdatePrimaryButton(text = "Check for updates", onClick = onCheckUpdates)
            }

            UpdateState.Checking -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Cyan
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Checking GitHub Releases…",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            is UpdateState.UpToDate -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Success,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "You're up to date (v${updateState.versionName})",
                        style = MaterialTheme.typography.bodySmall,
                        color = Success,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            is UpdateState.Error -> {
                Text(
                    text = "Couldn't check for updates: ${updateState.message}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Amber
                )
                Spacer(Modifier.height(6.dp))
                UpdatePrimaryButton(text = "Retry", onClick = onCheckUpdates)
            }

            is UpdateState.Available -> {
                val info = updateState.info
                Text(
                    text = "Update available: v${info.versionName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                val firstLine = info.notes.lineSequence()
                    .map { it.trim() }
                    .firstOrNull { it.isNotEmpty() && !it.startsWith("#") }
                if (firstLine != null) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = firstLine.removePrefix("- ").take(160),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UpdatePrimaryButton(
                        text = if (info.apkUrl != null) "Download update" else "Open release page",
                        onClick = {
                            if (info.apkUrl != null) onDownloadUpdate(info) else onOpenRelease(info.releaseUrl)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    if (info.apkUrl != null) {
                        Spacer(Modifier.width(8.dp))
                        TextButton(
                            onClick = { onOpenRelease(info.releaseUrl) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Details",
                                color = Cyan,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
                if (downloadEnqueued) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Download started. When it finishes, tap the download notification and approve Install to update.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Success
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdatePrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Cyan,
            contentColor = Color(0xFF031C24)
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold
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
            .liquidGlassSurface(
                shape = shape,
                tint = Panel,
                fallbackBorder = if (applied) Cyan else Stroke,
                highlight = if (applied) Cyan else Color.White
            )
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
