package com.codmcrosshair.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codmcrosshair.app.ui.components.GlassCard
import com.codmcrosshair.app.ui.components.ScreenHeader
import com.codmcrosshair.app.ui.components.TagPill
import com.codmcrosshair.app.ui.theme.Amber
import com.codmcrosshair.app.ui.theme.Cyan
import com.codmcrosshair.app.ui.theme.Success
import com.codmcrosshair.app.ui.theme.TextMuted
import com.codmcrosshair.app.ui.theme.TextPrimary
import com.codmcrosshair.app.ui.theme.TextSecondary

@Composable
fun GuideScreen(
    overlayGranted: Boolean,
    running: Boolean,
    onOpenOverlaySettings: () -> Unit,
    onOpenHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        ScreenHeader(
            title = "How to use",
            subtitle = "Three steps to a cleaner aim in CODM Garena — plus honest notes on what an overlay can and cannot do."
        )

        Spacer(Modifier.height(16.dp))

        StepCard(
            number = 1,
            title = "Allow display over other apps",
            body = "Android only lets an app draw on top of a game with the “Display over other apps” permission. Open the switch below, find Crosshair Studio in the list and turn it on — then come back."
        ) {
            if (overlayGranted) {
                TagPill(text = "Permission granted", color = Success)
            } else {
                Button(
                    onClick = onOpenOverlaySettings,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Cyan,
                        contentColor = Color(0xFF031C24)
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Open permission settings",
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        StepCard(
            number = 2,
            title = "Start your crosshair",
            body = "On the Home tab tap Start Crosshair. The first time, allow notifications so Android can show the Hide / Show / Stop controls in your shade. While this app is on screen the overlay stays hidden so it never covers the controls — it appears the moment you switch away."
        )

        Spacer(Modifier.height(12.dp))

        StepCard(
            number = 3,
            title = "Open CODM Garena",
            body = "Launch the game normally. The crosshair floats at screen center (plus any offset from Studio) and every tap and swipe passes straight through to the game. Pull down the notification shade to Hide it between matches or Stop it when you're done.",
            action = if (running) {
                { TagPill(text = "Overlay is live right now", color = Success) }
            } else {
                {
                    Button(
                        onClick = onOpenHome,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10303D),
                            contentColor = Cyan
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = "Go to Home to start",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        )

        Spacer(Modifier.height(18.dp))

        GlassCard(padding = PaddingValues(16.dp)) {
            Text(
                text = "Aim tips that actually matter",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(Modifier.height(10.dp))
            TipRow("White or Ice Cyan with the dark outline on stay readable on bright maps and in dark corners alike.")
            TipRow("Battle Royale: pick a small dot or cross + dot so distant targets stay visible.")
            TipRow("Multiplayer with SMGs: a slightly thicker cross or the Halo ring is easier to track while strafing.")
            TipRow("Keep the center gap around 4–8 dp so the middle of the screen stays clear.")
            TipRow("Tune while playing: start the overlay, open Studio, drag sliders and watch the preview — changes apply live to the running overlay.")
            TipRow("Want something unique? Pick the Custom shape in Studio and draw your own reticle cell by cell on the 9×9 grid.")
            TipRow("Liquid Glass UI is on by default. Tap the Liquid Glass pill in the top-right of the Home preview to switch between the glass look and the flat dark theme.")
            TipRow("Updates: open Home → App Updates. Auto-check looks for a newer GitHub release on launch; after downloading, tap the download notification and approve Install.")
        }

        Spacer(Modifier.height(12.dp))

        GlassCard(padding = PaddingValues(16.dp)) {
            Text(
                text = "Quick Settings tile",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Add the Crosshair tile to your Quick Settings panel (pull down the shade → edit tiles) to toggle the overlay mid-match without leaving the game. If overlay permission isn't granted yet, the tile opens this app instead.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        Spacer(Modifier.height(18.dp))

        GlassCard(padding = PaddingValues(16.dp)) {
            Text(
                text = "Honest notes",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(Modifier.height(10.dp))
            NoteRow(
                color = Amber,
                text = "No root, no game files, no ads, no analytics. Crosshair Studio is a plain display overlay. It does not read CODM memory, touch game data, or add any unfair in-game advantage. The internet permission is used only for the optional update check/download from GitHub Releases — your loadout never leaves your phone."
            )
            NoteRow(
                color = Amber,
                text = "Why the crosshair tops out around 80% on Android 12+. Android blocks touches that pass through opaque overlay windows. Staying at or below the system's touch-through opacity (about 80%) is what lets every tap reach the game underneath. Android 8–11 get the full 100%."
            )
            NoteRow(
                color = Amber,
                text = "Some games hide overlays. CODM, your device maker, or a tournament build may hide overlay windows over the game, and some devices handle overlays differently. If the crosshair disappears in-game or taps stop reaching the game, the game or system is blocking overlays — no app can bypass that."
            )
            NoteRow(
                color = Amber,
                text = "Play fair. Overlays may be restricted by a game's terms of service or by tournament rules. Use your own judgment and check the rules of any event you enter."
            )
        }

        Spacer(Modifier.height(12.dp))

        GlassCard(padding = PaddingValues(16.dp)) {
            Text(
                text = "About",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Crosshair Studio is an unofficial, fan-made companion app. It is not affiliated with, endorsed by, or sponsored by Activision, TiMi Studio Group, or Garena. Call of Duty: Mobile and Garena are trademarks of their respective owners.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "No accounts, no ads, no analytics. Your loadout is stored only on this device. Internet access is used only when Crosshair Studio checks GitHub Releases for an app update or downloads one — and auto-check can be turned off in App Updates. Android always asks you to confirm installing a downloaded APK; a sideloaded app cannot silently replace itself.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StepCard(
    number: Int,
    title: String,
    body: String,
    action: (@Composable () -> Unit)? = null
) {
    GlassCard(padding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0E2B38))
                    .border(1.dp, Cyan.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    color = Cyan,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (action != null) {
                    Spacer(Modifier.height(10.dp))
                    action()
                }
            }
        }
    }
}

@Composable
private fun TipRow(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .padding(top = 7.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(Cyan)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun NoteRow(color: Color, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .padding(top = 7.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
    }
}
