package com.codmcrosshair.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.codmcrosshair.app.model.CrosshairPreset
import com.codmcrosshair.app.model.Presets
import com.codmcrosshair.app.ui.components.CrosshairPreview
import com.codmcrosshair.app.ui.components.ScreenHeader
import com.codmcrosshair.app.ui.components.TagPill
import com.codmcrosshair.app.ui.components.categoryColor
import com.codmcrosshair.app.ui.theme.Cyan
import com.codmcrosshair.app.ui.theme.Panel
import com.codmcrosshair.app.ui.theme.Stroke
import com.codmcrosshair.app.ui.theme.TextMuted
import com.codmcrosshair.app.ui.theme.TextPrimary
import com.codmcrosshair.app.ui.theme.TextSecondary
import com.codmcrosshair.app.ui.theme.liquidGlassSurface

@Composable
fun PresetsScreen(
    activePresetId: String?,
    running: Boolean,
    onApply: (CrosshairPreset) -> Unit
) {
    var selectedCategory by rememberSaveable { mutableStateOf(Presets.CATEGORY_ALL) }
    val filtered = remember(selectedCategory) {
        if (selectedCategory == Presets.CATEGORY_ALL) {
            Presets.all
        } else {
            Presets.all.filter { it.category == selectedCategory }
        }
    }
    val rows = remember(filtered) { filtered.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            ScreenHeader(
                title = "Best Crosshairs",
                subtitle = "Hand-tuned reticles for CODM Garena. Tap a card to equip it — if the overlay is running, it updates on the spot."
            )
        }

        item(key = "filters") {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(Presets.categories, key = { it }) { category ->
                    CategoryChip(
                        label = category,
                        selected = category == selectedCategory,
                        onClick = { selectedCategory = category }
                    )
                }
            }
        }

        itemsIndexed(
            items = rows,
            key = { _, row -> row.joinToString("-") { it.id } }
        ) { _, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { preset ->
                    PresetGridCard(
                        preset = preset,
                        applied = activePresetId == preset.id,
                        onClick = { onApply(preset) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        item(key = "footer") {
            val note = if (running) {
                "Overlay is live — equip as many presets as you like and watch the preview update instantly."
            } else {
                "Tip: equip a preset here, then hit Start Crosshair on the Home tab to show it over CODM."
            }
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .liquidGlassSurface(
                shape = shape,
                tint = if (selected) Cyan else Panel,
                fallbackBorder = if (selected) Cyan else Stroke,
                highlight = Cyan,
                selected = selected,
                baseAlpha = 0.86f
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color(0xFF031C24) else TextSecondary,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
        )
    }
}

@Composable
private fun PresetGridCard(
    preset: CrosshairPreset,
    applied: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .liquidGlassSurface(
                shape = shape,
                tint = Panel,
                fallbackBorder = if (applied) Cyan else Stroke,
                highlight = if (applied) Cyan else Color.White
            )
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
        ) {
            CrosshairPreview(
                config = preset.config,
                modifier = Modifier.matchParentSize(),
                previewScale = 0.82f,
                rounded = 0.dp
            )
            if (applied) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Cyan)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color(0xFF031C24),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "EQUIPPED",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF031C24),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
        Column(Modifier.padding(12.dp)) {
            Text(
                text = preset.name,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = preset.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TagPill(text = preset.category, color = categoryColor(preset.category))
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (applied) "Applied" else "Equip",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (applied) Cyan else TextMuted,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
