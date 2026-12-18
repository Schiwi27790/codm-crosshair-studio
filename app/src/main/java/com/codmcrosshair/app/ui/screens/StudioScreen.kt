package com.codmcrosshair.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codmcrosshair.app.model.CUSTOM_GRID_CELLS
import com.codmcrosshair.app.model.CUSTOM_GRID_SIZE
import com.codmcrosshair.app.model.ColorOption
import com.codmcrosshair.app.model.CrosshairConfig
import com.codmcrosshair.app.model.CrosshairShape
import com.codmcrosshair.app.model.DEFAULT_CUSTOM_PATTERN
import com.codmcrosshair.app.model.Palette
import com.codmcrosshair.app.model.Presets
import com.codmcrosshair.app.model.normalizeCustomPattern
import com.codmcrosshair.app.model.toggleCustomCell
import com.codmcrosshair.app.overlay.CrosshairRenderer
import com.codmcrosshair.app.ui.components.CrosshairPreview
import com.codmcrosshair.app.ui.components.GlassCard
import com.codmcrosshair.app.ui.components.LabeledSlider
import com.codmcrosshair.app.ui.components.SectionLabel
import com.codmcrosshair.app.ui.components.ToggleRow
import com.codmcrosshair.app.ui.components.dpText
import com.codmcrosshair.app.ui.components.sampleConfigFor
import com.codmcrosshair.app.ui.components.signedDpText
import com.codmcrosshair.app.ui.theme.Cyan
import com.codmcrosshair.app.ui.theme.Panel
import com.codmcrosshair.app.ui.theme.PanelHigh
import com.codmcrosshair.app.ui.theme.Stroke
import com.codmcrosshair.app.ui.theme.Success
import com.codmcrosshair.app.ui.theme.TextMuted
import com.codmcrosshair.app.ui.theme.TextPrimary
import com.codmcrosshair.app.ui.theme.TextSecondary
import com.codmcrosshair.app.ui.theme.liquidGlassSurface
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun StudioScreen(
    config: CrosshairConfig,
    activePreset: String?,
    running: Boolean,
    onChange: (CrosshairConfig) -> Unit,
    onReset: () -> Unit
) {
    val preset = Presets.byId(activePreset)
    val shape = config.shape
    val isCustom = shape == CrosshairShape.CUSTOM
    val needsSize = shape != CrosshairShape.DOT
    val needsThickness = shape != CrosshairShape.DOT && !isCustom
    val needsGap = shape != CrosshairShape.DOT && shape != CrosshairShape.HALO && !isCustom
    val needsDot = shape != CrosshairShape.CLASSIC && !isCustom

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(10.dp))

        // Header + quick actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Studio",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (preset != null) {
                        "Starting from ${preset.name} · edits save as custom"
                    } else {
                        "Custom build · saved automatically"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionPill(Icons.Rounded.Shuffle, "Random") {
                    onChange(randomCrosshair())
                }
                ActionPill(Icons.Rounded.Refresh, "Reset", onReset)
            }
        }

        Spacer(Modifier.height(14.dp))

        // Live preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Stroke, RoundedCornerShape(24.dp))
        ) {
            CrosshairPreview(
                config = config,
                modifier = Modifier.matchParentSize(),
                previewScale = 1f,
                rounded = 0.dp
            )
            StudioChip(
                text = if (running) "LIVE · MATCHES OVERLAY" else "PREVIEW · MATCHES OVERLAY",
                dotColor = if (running) Success else Cyan,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        // Shape picker
        SectionLabel("SHAPE")
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val shapeOptions = listOf(CrosshairShape.CUSTOM) +
                CrosshairShape.entries.filter { it != CrosshairShape.CUSTOM }
            items(shapeOptions, key = { it.name }) { item ->
                ShapeOption(
                    shape = item,
                    selected = item == shape,
                    onClick = { onChange(config.copy(shape = item)) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = shape.hint,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )

        if (isCustom) {
            Spacer(Modifier.height(14.dp))
            CustomPatternEditor(config = config, onChange = onChange)
        }

        Spacer(Modifier.height(18.dp))

        // Color picker
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel("COLOR")
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(Color(config.color))
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = Palette.nameOf(config.color),
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Palette.colors, key = { it.argb }) { option ->
                ColorSwatch(
                    option = option,
                    selected = option.argb == config.color,
                    onClick = { onChange(config.copy(color = option.argb)) }
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Tune card
        GlassCard(padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
            SectionLabel("TUNE")
            Spacer(Modifier.height(4.dp))

            if (needsSize) {
                LabeledSlider(
                    label = when (shape) {
                        CrosshairShape.HALO -> "Ring radius"
                        CrosshairShape.CUSTOM -> "Pattern size"
                        else -> "Arm length"
                    },
                    value = config.size,
                    range = 6f..60f,
                    step = 0.5f,
                    valueLabel = "${dpText(config.size)} dp"
                ) { onChange(config.copy(size = it)) }
            }
            if (needsThickness) {
                LabeledSlider(
                    label = "Thickness",
                    value = config.thickness,
                    range = 1f..6f,
                    step = 0.1f,
                    valueLabel = "${dpText(config.thickness)} dp"
                ) { onChange(config.copy(thickness = it)) }
            }
            if (needsGap) {
                LabeledSlider(
                    label = "Center gap",
                    value = config.gap,
                    range = 0f..20f,
                    step = 0.5f,
                    valueLabel = "${dpText(config.gap)} dp"
                ) { onChange(config.copy(gap = it)) }
            }
            if (needsDot) {
                LabeledSlider(
                    label = "Dot radius",
                    value = config.dotSize,
                    range = 1f..8f,
                    step = 0.1f,
                    valueLabel = "${dpText(config.dotSize)} dp"
                ) { onChange(config.copy(dotSize = it)) }
            }
            LabeledSlider(
                label = "Opacity",
                value = config.opacity,
                range = 0.2f..1f,
                step = 0.05f,
                valueLabel = "${(config.opacity * 100f).roundToInt()}%"
            ) { onChange(config.copy(opacity = it)) }

            Spacer(Modifier.height(4.dp))
            ToggleRow(
                title = "Dark outline",
                subtitle = "Black edge keeps the reticle readable on bright maps",
                checked = config.outline
            ) { onChange(config.copy(outline = it)) }
        }

        Spacer(Modifier.height(18.dp))

        // Position card
        GlassCard(padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel("POSITION", Modifier.weight(1f))
                if (config.offsetX != 0f || config.offsetY != 0f) {
                    TextButton(
                        onClick = { onChange(config.copy(offsetX = 0f, offsetY = 0f)) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "Re-center",
                            style = MaterialTheme.typography.labelMedium,
                            color = Cyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Text(
                text = "Nudge the overlay away from exact screen center — handy when a notch or cutout shifts the game view. Positive X moves right, positive Y moves down.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(4.dp))
            LabeledSlider(
                label = "Horizontal offset",
                value = config.offsetX,
                range = -80f..80f,
                step = 1f,
                valueLabel = signedDpText(config.offsetX)
            ) { onChange(config.copy(offsetX = it)) }
            LabeledSlider(
                label = "Vertical offset",
                value = config.offsetY,
                range = -80f..80f,
                step = 1f,
                valueLabel = signedDpText(config.offsetY)
            ) { onChange(config.copy(offsetY = it)) }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = if (running) {
                "Changes are live and save automatically. The overlay is hidden only while this app is on screen — switch back to CODM to see it."
            } else {
                "Changes save automatically. Start the crosshair from Home, then leave the app to see it over CODM Garena."
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Heads-up: Android 12+ caps touch-through overlay windows at about 80% opacity so taps reach the game. Previews already include that cap; Android 8–11 get the full 100%.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        Spacer(Modifier.height(22.dp))
    }
}

private fun randomCrosshair(): CrosshairConfig {
    val shape = CrosshairShape.entries.filter { it != CrosshairShape.CUSTOM }.random()
    val size = when (shape) {
        CrosshairShape.HALO -> Random.nextInt(9, 19).toFloat()
        CrosshairShape.RANGE -> Random.nextInt(20, 37).toFloat()
        else -> Random.nextInt(13, 31).toFloat()
    }
    val gap = if (shape == CrosshairShape.RANGE) {
        Random.nextInt(5, 12).toFloat()
    } else {
        Random.nextInt(3, 10).toFloat()
    }
    val dotSize = if (shape == CrosshairShape.DOT) {
        Random.nextInt(24, 42) * 0.1f
    } else {
        Random.nextInt(16, 35) * 0.1f
    }
    return CrosshairConfig(
        shape = shape,
        color = Palette.colors.random().argb,
        size = size,
        thickness = Random.nextInt(8, 16) * 0.2f,
        gap = gap,
        dotSize = dotSize,
        outline = true,
        opacity = 1f,
        offsetX = 0f,
        offsetY = 0f
    )
}

@Composable
private fun ActionPill(icon: ImageVector, label: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .liquidGlassSurface(
                shape = shape,
                tint = PanelHigh,
                fallbackBorder = Stroke,
                baseAlpha = 0.88f
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Cyan,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun StudioChip(text: String, dotColor: Color, modifier: Modifier = Modifier) {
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
private fun CustomPatternEditor(config: CrosshairConfig, onChange: (CrosshairConfig) -> Unit) {
    val pattern = normalizeCustomPattern(config.customPattern)
    val filled = pattern.count { it == '#' }
    GlassCard(padding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                SectionLabel("CUSTOM GRID")
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "$filled of $CUSTOM_GRID_CELLS cells on · tap cells to draw",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            TextButton(
                onClick = {
                    onChange(
                        config.copy(
                            customPattern = if (filled > 0) {
                                ".".repeat(CUSTOM_GRID_CELLS)
                            } else {
                                DEFAULT_CUSTOM_PATTERN
                            }
                        )
                    )
                },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
            ) {
                Text(
                    text = if (filled > 0) "Clear" else "Example",
                    style = MaterialTheme.typography.labelMedium,
                    color = Cyan,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val gap = 2.dp
            val cell = (maxWidth - gap * (CUSTOM_GRID_SIZE - 1).toFloat()) / CUSTOM_GRID_SIZE.toFloat()
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(gap),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (row in 0 until CUSTOM_GRID_SIZE) {
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        for (col in 0 until CUSTOM_GRID_SIZE) {
                            val index = row * CUSTOM_GRID_SIZE + col
                            val on = pattern[index] == '#'
                            val cellShape = RoundedCornerShape(4.dp)
                            Box(
                                modifier = Modifier
                                    .size(cell)
                                    .clip(cellShape)
                                    .background(if (on) Color(config.color) else PanelHigh)
                                    .border(
                                        width = 1.dp,
                                        color = if (on) Color.White.copy(alpha = 0.35f) else Stroke,
                                        shape = cellShape
                                    )
                                    .clickable {
                                        onChange(
                                            config.copy(
                                                customPattern = toggleCustomCell(pattern, index)
                                            )
                                        )
                                    }
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Your drawing renders with the selected color, outline and opacity. Scale it with the Pattern size slider below.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
private fun ShapeOption(shape: CrosshairShape, selected: Boolean, onClick: () -> Unit) {
    val boxShape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .liquidGlassSurface(
                    shape = boxShape,
                    tint = if (selected) Color(0xFF0E2B38) else Panel,
                    fallbackBorder = if (selected) Cyan else Stroke,
                    highlight = if (selected) Cyan else Color.White,
                    baseAlpha = if (selected) 1f else 0.82f
                )
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawIntoCanvas { canvas ->
                    CrosshairRenderer.draw(
                        canvas = canvas.nativeCanvas,
                        cx = size.width / 2f,
                        cy = size.height / 2f,
                        config = sampleConfigFor(shape).copy(
                            color = if (selected) 0xFF35E0FF.toInt() else 0xFFEAF2FF.toInt()
                        ),
                        unit = 1.dp.toPx()
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = shape.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Cyan else TextSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ColorSwatch(option: ColorOption, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .border(2.dp, if (selected) Cyan else Color.Transparent, CircleShape)
            .padding(4.dp)
            .clip(CircleShape)
            .background(Color(option.argb))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "${option.name} selected",
                tint = Color(0xCC031C24),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
