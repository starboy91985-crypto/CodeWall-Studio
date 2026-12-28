# CodeWall Studio — Code to Live Wallpaper

**Developer:** `starboyzind` ([Instagram](https://instagram.com/starboyzind))

Turn **HTML, CSS, JavaScript, Offline Python, and GLSL Shaders** into 60fps Live or Static Android Wallpapers with Material 3 UI, sandboxed execution, live weather/location integration, and anti-tamper protection.

---

## Download Latest Release (`v1.0.6`)
- **Standard APK (Android 8.0+ / Recommended):** [Download CodeWall-Studio-v1.0.6-release.apk (3.3 MB, Signed v2/v3)](https://github.com/starboy91985-crypto/CodeWall-Studio/raw/v1.0.6/releases/CodeWall-Studio-v1.0.6-release.apk)
- **Legacy APK (Android 5.0 – 7.1 / Parse Error Fix):** [Download CodeWall-Studio-v1.0.6-legacy-android5-7-release.apk (Signed v1/v2/v3)](https://github.com/starboy91985-crypto/CodeWall-Studio/raw/v1.0.6/releases/CodeWall-Studio-v1.0.6-legacy-android5-7-release.apk)
  > **Note:** Agar aapke phone mein **"Parse error: There was a problem parsing the package"** aa raha hai (Android 5.0, 6.0, ya 7.0/7.1 phones), to upar wala **Legacy APK** download karke install karein.
- **[View Releases](https://github.com/starboy91985-crypto/CodeWall-Studio/releases/tag/v1.0.6)**

---

## Screenshots

| Welcome & Privacy | Wallpaper Gallery | Code Editor | Fullscreen Live Preview |
| :---: | :---: | :---: | :---: |
| ![Welcome](screenshots/01-welcome.jpg) | ![Gallery](screenshots/02-gallery.jpg) | ![Editor](screenshots/03-editor.jpg) | ![Live Preview](screenshots/04-preview.jpg) |

---

## Key Features
- **5 Code Modes:** Single-File HTML, Split Web (HTML/CSS/JS), Pure CSS Art, **100% Offline Python-to-Canvas**, and **GLSL Fragment Shaders**.
- **True Android Live Wallpaper Service:** Hardware-accelerated `WallpaperService` with automatic battery-saving pause when offscreen, 30/60 FPS cap, and touch pass-through.
- **Built-In Starters & Interactive Wallpapers:**
  - *starboyzind Touch Reactor* (Protected, touch-reactive neon particles & ripples)
  - *Live Weather Village* (Day/night, moving cars, real weather via Location)
  - *Interactive Living Snake* (Grows over time & flees when touched)
  - *Global Live Weather Micro-Dot* (Premium Ads Unlock, real lunar phase & micro-dot weather)
  - *Random Message Rain*, *Python Neon Spirograph*, *Neon Matrix Digital Rain*, *Aurora Liquid Mesh*, and more.
- **Auto Daily Wallpapers & In-App Updater:** Fetches encrypted daily wallpapers & app updates (`AES-256-GCM`) automatically with zero manual reinstall needed.
- **AdMob Rewarded Unlock & Cooldown:** Watch a short rewarded ad to unlock Premium wallpapers for 15 minutes, plus automatic 5-minute ad-free banner cooldown.
- **Security Hardening:** `AppIntegrityGuard` signature verification, `allowBackup="false"`, cleartext HTTP blocked, R8 obfuscation, and strict WebView sandboxing.
