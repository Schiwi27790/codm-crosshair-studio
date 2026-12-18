# Crosshair Studio — CODM Garena companion

An unofficial, native Android app that puts a crisp, fully customizable crosshair on top of
**Call of Duty: Mobile (Garena)** — or any other game — using Android's "Display over other
apps" overlay. No root, no game files touched, no internet permission.

> Fan-made companion app. Not affiliated with, endorsed by, or sponsored by Activision,
> TiMi Studio Group, or Garena. See [Honest notes](#honest-notes).

## Features

- **Real in-game crosshair overlay** — a transparent, non-touchable window drawn over the
  game; every tap and swipe passes through to CODM.
- **Live previews that match the overlay 1:1** — the same Canvas renderer drives both the
  in-app previews and the real overlay, including Android 12+'s touch-through opacity cap.
- **FPS-friendly overlay** — the overlay window is only as big as the reticle itself, not
  full-screen, so the compositor isn't blending a full-screen transparent layer over the
  game every frame.
- **20 hand-tuned presets** grouped into MP, BR, Sniper and Style:
  Garena Classic, Pro Cross, Ghost Dot, Neon Pulse, Pink Rush, Lime Reflex, Sniper Hairline,
  Longshot T, Halo Lock, X Marks, Chevron Ace, Violet Range, Quick Red Dot, Stealth Mono,
  Bracket Lock, Ring Reflex, Diamond Focus, Triangle Tactical, Split Zero and Quad Spark.
- **Crosshair Studio** — build your own:
  - 14 built-in shapes: Classic, Dot, Cross + Dot, Halo, T-Shape, X-Shape, Chevron, Range,
    Ring Cross, Brackets, Diamond, Triangle, Split Cross, Quad Dot
  - **Custom shape** — draw your own reticle cell by cell on a 9×9 grid (saved with your loadout)
  - 10-color palette
  - Arm length / ring radius / pattern size, thickness, center gap, dot radius, opacity
  - Dark outline for bright maps
  - Horizontal / vertical offsets (compensate for notches or a shifted game view)
  - Randomize and Reset
- **Changes apply live** — tweak a slider and the running overlay repaints immediately.
- **Liquid Glass UI** — an animated flowing-orb backdrop with translucent frosted cards,
  glossy light sheen and prismatic rims. Toggle it any time with the **Liquid Glass** pill
  in the top-right of the Home preview (settings are remembered). Built from lightweight
  gradients instead of blur passes so it stays smooth on low-end phones.
- **App updates built in** — Home → App Updates checks GitHub Releases. Auto-check runs at
  launch (can be switched off); when a newer version exists, one tap starts the APK download
  via Android's DownloadManager and its notification opens the installer.
- **Performance tuned**:
  - The overlay window is sized to the reticle, never full-screen.
  - Preview backdrops are cached bitmaps, so dragging sliders only repaints the crosshair.
  - Slider changes update a running overlay directly instead of sending a new service intent.
  - Loadout + preset saves are batched into one SharedPreferences write.
- **Always out of your way** — the overlay hides itself while Crosshair Studio's own UI is
  on screen, so it never covers the controls you are tuning.
- **Notification controls** — ongoing notification with Hide / Show and Stop actions.
- **Quick Settings tile** — add the "Crosshair" tile and toggle it mid-match without leaving
  the game.
- **Private by design** — no accounts, no ads, no analytics, and your loadout stays on-device.
  The `INTERNET` permission is used only for the optional GitHub update check/download.

## Install

1. Download the latest APK from
   [Releases](https://github.com/Schiwi27790/codm-crosshair-studio/releases/latest)
   (or grab the `CrosshairStudio-debug` artifact from the Actions tab).
2. Open the APK and allow "Install unknown apps" for your browser/file manager if asked.
3. Launch **Crosshair Studio**.

### First-run setup

1. **Home → Start Crosshair.** If asked, allow Crosshair Studio in
   **Display over other apps**. You are taken straight to the right system screen.
2. Allow **notifications** on Android 13+ so the Hide / Show / Stop notification appears
   (the overlay still works without it, you just lose the shade controls).
3. Open **CODM Garena**. The crosshair sits at screen center with every touch passing
   through to the game.
4. Pull down the notification shade to **Hide** / **Show** / **Stop** it at any time, or add
   the **Crosshair** Quick Settings tile for one-tap toggling.

## Build

Requirements: JDK 17, Android SDK with platform 34 and build-tools 34.0.0.

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

On Termux (ARM phone) the helper script detects the native `aapt2` automatically:

```bash
./scripts/build_apk.sh
```

CI: `.github/workflows/build.yml` builds the debug APK on every push to `main` and uploads it
as a downloadable artifact.

## Tech stack

- Kotlin, Jetpack Compose (Material 3, Compose BOM 2024.06), single Activity
- `WindowManager` overlay (`TYPE_APPLICATION_OVERLAY`) drawn with a custom `View`/`Canvas`
- Foreground service with `specialUse` type (Android 14 compliant)
- Quick Settings `TileService`
- `SharedPreferences` persistence; `minSdk 26`, `targetSdk 34`
- Package: `com.codmcrosshair.app`

## Permissions

| Permission | Why |
| --- | --- |
| `SYSTEM_ALERT_WINDOW` ("Display over other apps") | Draw the crosshair above games; granted by the user in system settings. |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Keep the overlay alive reliably while a game is open. |
| `POST_NOTIFICATIONS` | Show the Hide / Show / Stop notification and update download status on Android 13+. |
| `INTERNET` | Optional update check/download from GitHub Releases only; no ads, analytics or tracking. |

There is no tracking SDK and no network code other than the GitHub Releases update check.

## Honest notes

- **No root or game modification.** This is a plain display overlay. It does not read CODM
  memory, modify game data, or add any unfair in-game advantage.
- **Android 12+ caps overlay opacity around 80%.** To keep taps passing through a
  `TYPE_APPLICATION_OVERLAY` window, Android 12+ blocks touches unless the window's
  `LayoutParams.alpha` is at or below the system's maximum obscuring opacity (0.8 by
  default). The app sets the window to that cap; Android 8–11 get the full 100%. Previews
  apply the same cap so they stay accurate.
- **Some games hide overlays.** CODM, OEM skins, or tournament builds may hide overlay
  windows over the game or otherwise block them. If the crosshair is not visible in-game or
  taps stop reaching the game, the app or system is blocking overlays and no third-party app
  can bypass that.
- **Updates need your confirmation.** The built-in updater can auto-check GitHub Releases
  and download the new APK in the background. Android does not let a sideloaded app install
  an update silently: tap the download notification and approve the system Install prompt
  (you may need to allow "Install unknown apps" for your download/file manager once).
- **Play fair.** Overlays may be restricted by a game's terms of service or tournament
  rules. Use your own judgment and check the rules of any event you enter.

## Disclaimer

Crosshair Studio is an unofficial fan project. It is not affiliated with, endorsed by, or
sponsored by Activision, TiMi Studio Group, or Garena. Call of Duty: Mobile and Garena are
trademarks of their respective owners.
