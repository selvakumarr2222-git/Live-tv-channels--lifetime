# LiveTV Tamil & English (Android TV, Tablet & Phone)

A TV-first native Android Live TV app built with **Kotlin**, **Jetpack Compose**, **Media3 (ExoPlayer HLS)**, and the **official YouTube IFrame Player API** — designed for **Android TV / Google TV**, **Tablets**, and **Phones** from a single APK.

## Features

### Android TV (Primary Focus)
- Leanback launcher support (`LEANBACK_LAUNCHER` + `tv_banner`) and universal compatibility (`leanback` and `touchscreen` marked optional).
- Full D-pad remote navigation with crisp focus rings (plus optional **High-Contrast Focus** yellow border and **Reduce Motion** mode).
- Real set-top-box remote controls:
  - `CH+` / `CH-` or `↑` / `↓` (when overlay is hidden) → next / previous channel
  - `OK` / `Enter` / `Space` → show controls or toggle Play/Pause
  - `0`–`9` keys → direct channel number jump (e.g. `1` → Polimer News, `2` → Thanthi TV, `16` → WION)
  - `Guide` / `Menu` / `Info` / `G` → slide-over Live TV Guide
  - `Play/Pause`, `Play`, `Pause`, `Mute`, `Next`, `Previous` hardware media keys
  - `Back` dismisses Settings → Guide → Controls → double-press Back exits app
- Prevents WebView focus trapping on TV: Play/Pause/Mute/Reload are dispatched through the YouTube IFrame JS bridge while D-pad focus stays inside the native UI.

### Android Phone & Tablet Gestures & Accessibility
- **Single tap**: toggle playback controls
- **Double tap**: Play / Pause
- **Vertical swipe (left half)**: screen brightness with HUD indicator
- **Vertical swipe (right half)**: media volume with HUD indicator
- **Horizontal swipe**: previous / next channel surfing
- **Picture-in-Picture (PiP)**: automatic on Home/leave while playing, plus PiP button in control bar
- **Accessibility**: `contentDescription` / `stateDescription` / `liveRegion` TalkBack announcements on every control, channel row, HUD update, and status banner; minimum large touch targets; toggleable touch gestures, high-contrast focus ring, and reduce motion.

### Hybrid Playback & Future GitHub Playlist Ready
- **Built-in 20 verified channels** (Tamil News, Public/Infotainment, English News):
  - Tamil: Polimer News, Thanthi TV, Puthiya Thalaimurai, Sun News, News18 Tamil Nadu, News7 Tamil, News7 Tamil PRIME, News Tamil 24×7, Sathiyam News, Kalaignar Seithigal, Jaya Plus, Malai Murasu 24×7, DD Tamil News, DD Tamil, Makkal TV
  - English: WION, NDTV, Al Jazeera English, France 24 English, Euronews English
- **Error 153-safe YouTube WebView embed**: uses `loadDataWithBaseURL` + `strict-origin-when-cross-origin` referrer policy.
- **Embed-blocked recovery**: shows a clean fallback card with **Retry**, **Open on YouTube**, and **Next Channel** if a broadcaster disables embedding or goes off-air.
- **Auto-reconnect**: gently reconnects when a live broadcast restarts (around the 12–24h cycle).
- **Ready for GitHub free live channels**: open **Settings → GitHub Free Channels (M3U / JSON)** and paste any raw GitHub `.m3u` or `.json` URL (see [`channels.json`](./channels.json) and [`sample.m3u`](./sample.m3u)).

## Build

Open in Android Studio (Meerkat / Ladybug or newer) or run from the terminal:

```bash
./gradlew testDebugUnitTest assembleDebug
```

Output APK:
`app/build/outputs/apk/debug/app-debug.apk`

To install on an Android TV / phone / tablet over ADB:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
