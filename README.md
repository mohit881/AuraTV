# AuraTV — Minimal 16:9 Android TV Launcher

A clean, lightweight, ad-free Android TV Home Launcher built with Kotlin & Jetpack Compose, locked to a 16:9 landscape aspect ratio with full D-pad remote support.

## Features
- **True 16:9 TV Canvas**: Locked landscape orientation with overscan-safe margins and exact 16:9 app cards.
- **Auto-Discovers Real Apps**: Lists both Android TV (`LEANBACK_LAUNCHER`) and sideloaded apps automatically.
- **4 Minimal Themes**: OLED Pure Black, Midnight Ambient, Warm Slate, and Deep Forest.
- **3 Card Styles**: Wide 16:9 Cards, Compact Squares, and Pure Text mode.
- **Pin & Hide Apps**: Keep your home screen clutter-free via the slide-over Settings drawer.
- **System & Tools Row**: Direct shortcuts to TV Settings, Network, Apps, Display, and Bluetooth Remotes.

## Option 1: Build APK in the Cloud (No Android Studio Needed)
1. Create a new repository on GitHub and upload all files from this folder.
2. Go to the **Actions** tab → **Build AuraTV APK** → click **Run workflow**.
3. Once finished (~2 minutes), download **AuraTV-APKs** from the Artifacts section.

## Option 2: Build APK Locally in Android Studio
1. Open this folder in **Android Studio** (Ladybug or newer).
2. Let Gradle sync.
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Find the APK at `app/build/outputs/apk/debug/app-debug.apk`.

## Install on Your Android TV
### Via ADB (Recommended)
```bash
adb connect <TV_IP_ADDRESS>:5555
adb install app-debug.apk
```
To set AuraTV as your default Home Launcher:
```bash
adb shell cmd package set-home-activity com.auratv.launcher/.MainActivity
```

### Without a PC
Transfer `app-debug.apk` to your TV using **Send Files to TV** (from Google Play) and install it with a file manager, then use **Launcher Manager** or press Home to select AuraTV.
