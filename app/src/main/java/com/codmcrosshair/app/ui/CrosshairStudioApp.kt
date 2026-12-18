package com.codmcrosshair.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.codmcrosshair.app.data.AppUpdater
import com.codmcrosshair.app.data.Prefs
import com.codmcrosshair.app.data.UpdateInfo
import com.codmcrosshair.app.data.UpdateState
import com.codmcrosshair.app.model.CrosshairConfig
import com.codmcrosshair.app.model.CrosshairPreset
import com.codmcrosshair.app.model.Presets
import com.codmcrosshair.app.overlay.CrosshairOverlayService
import com.codmcrosshair.app.ui.screens.GuideScreen
import com.codmcrosshair.app.ui.screens.HomeScreen
import com.codmcrosshair.app.ui.screens.PresetsScreen
import com.codmcrosshair.app.ui.screens.StudioScreen
import com.codmcrosshair.app.ui.theme.Bg
import com.codmcrosshair.app.ui.theme.BgElevated
import com.codmcrosshair.app.ui.theme.Cyan
import com.codmcrosshair.app.ui.theme.LiquidGlassBackground
import com.codmcrosshair.app.ui.theme.LocalLiquidGlass
import com.codmcrosshair.app.ui.theme.Stroke
import com.codmcrosshair.app.ui.theme.TextMuted
import com.codmcrosshair.app.ui.theme.TextPrimary
import kotlinx.coroutines.launch

enum class StudioTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Rounded.Home),
    Presets("Presets", Icons.Rounded.GridView),
    Studio("Studio", Icons.Rounded.Tune),
    Guide("Guide", Icons.AutoMirrored.Rounded.MenuBook)
}

@Composable
fun CrosshairStudioApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var tab by rememberSaveable { mutableStateOf(StudioTab.Home) }
    var config by remember { mutableStateOf(Prefs.loadConfig(context)) }
    var activePreset by remember {
        mutableStateOf(Prefs.loadActivePreset(context)?.takeIf { Presets.byId(it) != null })
    }
    var running by remember { mutableStateOf(CrosshairOverlayService.isRunning) }
    var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var pendingStart by remember { mutableStateOf(false) }
    var startRequested by remember { mutableStateOf(false) }
    var liquidGlass by remember { mutableStateOf(Prefs.loadLiquidGlass(context)) }
    var autoUpdate by remember { mutableStateOf(Prefs.loadAutoUpdate(context)) }
    var updateState by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }
    var downloadEnqueued by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val startNow: () -> Unit = {
        running = CrosshairOverlayService.start(context)
    }

    // Returning from the "Display over other apps" settings screen.
    val overlaySettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val granted = Settings.canDrawOverlays(context)
        overlayGranted = granted
        if (pendingStart) {
            pendingStart = false
            if (granted) startRequested = true
        }
    }

    // Whatever the user answers for notifications, the overlay still works.
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        startNow()
    }

    // Keep service/permission state fresh whenever this screen comes back to the front.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = Settings.canDrawOverlays(context)
                overlayGranted = granted
                running = CrosshairOverlayService.isRunning
                if (running && !granted) {
                    CrosshairOverlayService.stop(context)
                    running = false
                }
                if (pendingStart && granted) {
                    pendingStart = false
                    startRequested = true
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Single place that kicks off the start flow: ask for notifications on Android 13+
    // first (if needed), then launch the overlay service.
    LaunchedEffect(startRequested) {
        if (!startRequested) return@LaunchedEffect
        startRequested = false
        if (!Settings.canDrawOverlays(context)) return@LaunchedEffect
        val needsNotificationPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needsNotificationPermission) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startNow()
        }
    }

    fun launchOverlaySettings() {
        val packageUri = Uri.parse("package:${context.packageName}")
        try {
            overlaySettingsLauncher.launch(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, packageUri))
        } catch (_: Throwable) {
            try {
                overlaySettingsLauncher.launch(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
            } catch (_: Throwable) {
                // No settings screen available on this device — nothing more we can do.
            }
        }
    }

    val toggleOverlay: () -> Unit = {
        if (running) {
            CrosshairOverlayService.stop(context)
            running = false
        } else if (!overlayGranted) {
            pendingStart = true
            launchOverlaySettings()
        } else {
            startRequested = true
        }
    }

    val applyConfig: (CrosshairConfig, String?) -> Unit = { newConfig, presetId ->
        config = newConfig
        activePreset = presetId
        Prefs.saveLoadout(context, newConfig, presetId)
        CrosshairOverlayService.refresh(context)
    }

    val applyPreset: (CrosshairPreset) -> Unit = { preset ->
        applyConfig(preset.config, preset.id)
    }

    val toggleLiquidGlass: () -> Unit = {
        val next = !liquidGlass
        liquidGlass = next
        Prefs.saveLiquidGlass(context, next)
    }

    val checkForUpdates: (Boolean) -> Unit = { userInitiated ->
        if (updateState !is UpdateState.Checking) {
            updateState = UpdateState.Checking
            downloadEnqueued = false
            scope.launch {
                val result = AppUpdater.checkLatest()
                if (result is UpdateState.Error && !userInitiated) {
                    // Don't nag on background auto-checks; retry on a later launch.
                    updateState = UpdateState.Idle
                } else {
                    updateState = result
                    if (result !is UpdateState.Error) {
                        Prefs.saveLastUpdateCheck(context, System.currentTimeMillis())
                    }
                }
            }
        }
    }

    val changeAutoUpdate: (Boolean) -> Unit = { enabled ->
        autoUpdate = enabled
        Prefs.saveAutoUpdate(context, enabled)
        if (enabled) checkForUpdates(false)
    }

    val downloadUpdate: (UpdateInfo) -> Unit = { info ->
        if (AppUpdater.enqueueDownload(context, info)) {
            downloadEnqueued = true
        } else {
            updateState = UpdateState.Error("Could not start the download")
        }
    }

    val openReleasePage: (String) -> Unit = { url ->
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Throwable) {
            // No browser available — the URL is shown in the release notes on GitHub.
        }
    }

    LaunchedEffect(Unit) {
        val sixHours = 6L * 60L * 60L * 1000L
        if (autoUpdate && System.currentTimeMillis() - Prefs.loadLastUpdateCheck(context) > sixHours) {
            checkForUpdates(false)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
    ) {
        if (liquidGlass) {
            LiquidGlassBackground(modifier = Modifier.fillMaxSize())
        }
        CompositionLocalProvider(LocalLiquidGlass provides liquidGlass) {
            Scaffold(
                containerColor = if (liquidGlass) Color.Transparent else Bg,
                contentColor = TextPrimary,
                bottomBar = {
                    StudioBottomBar(
                        current = tab,
                        onSelect = { tab = it },
                        liquidGlass = liquidGlass
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (tab) {
                        StudioTab.Home -> HomeScreen(
                            config = config,
                            activePreset = activePreset,
                            running = running,
                            overlayGranted = overlayGranted,
                            onToggle = toggleOverlay,
                            onApplyPreset = applyPreset,
                            onOpenStudio = { tab = StudioTab.Studio },
                            onOpenGuide = { tab = StudioTab.Guide },
                            onToggleLiquidGlass = toggleLiquidGlass,
                            updateState = updateState,
                            autoUpdate = autoUpdate,
                            downloadEnqueued = downloadEnqueued,
                            onAutoUpdateChange = changeAutoUpdate,
                            onCheckUpdates = { checkForUpdates(true) },
                            onDownloadUpdate = downloadUpdate,
                            onOpenRelease = openReleasePage
                        )

                        StudioTab.Presets -> PresetsScreen(
                            activePresetId = activePreset,
                            running = running,
                            onApply = applyPreset
                        )

                        StudioTab.Studio -> StudioScreen(
                            config = config,
                            activePreset = activePreset,
                            running = running,
                            onChange = { newConfig -> applyConfig(newConfig, null) },
                            onReset = {
                                val target = Presets.byId(activePreset) ?: Presets.default
                                applyPreset(target)
                            }
                        )

                        StudioTab.Guide -> GuideScreen(
                            overlayGranted = overlayGranted,
                            running = running,
                            onOpenOverlaySettings = {
                                pendingStart = false
                                launchOverlaySettings()
                            },
                            onOpenHome = { tab = StudioTab.Home }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioBottomBar(
    current: StudioTab,
    onSelect: (StudioTab) -> Unit,
    liquidGlass: Boolean
) {
    val barColor = if (liquidGlass) Color(0xCC070C16) else BgElevated
    val dividerColor = if (liquidGlass) Color(0x38FFFFFF) else Stroke
    val indicatorColor = if (liquidGlass) Color(0x4D35E0FF) else Color(0xFF0D2A36)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(barColor)
    ) {
        HorizontalDivider(color = dividerColor)
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            StudioTab.entries.forEach { item ->
                val selected = current == item
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(item) },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Cyan,
                        selectedTextColor = Cyan,
                        indicatorColor = indicatorColor,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    )
                )
            }
        }
    }
}
