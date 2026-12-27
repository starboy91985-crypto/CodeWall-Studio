# CodeWall Studio — Code to Live Wallpaper

**Developer:** `starboyzind` ([Instagram](https://instagram.com/starboyzind))

Turn **HTML, CSS, JavaScript, Offline Python, and GLSL Shaders** into 60fps Live or Static Android Wallpapers with Material 3 UI, sandboxed execution, and anti-tamper protection.

## Features
- **5 Code Modes:** Single-File HTML, Split Web (HTML/CSS/JS), Pure CSS Art, 100% Offline Python-to-Canvas, and GLSL Fragment Shaders.
- **Live Wallpaper Service:** Hardware-accelerated `WallpaperService` with visibility-aware battery pause, 30/60 FPS cap, and touch pass-through.
- **Protected `starboyzind` Touch Reactor Wallpaper:** Locked (non-deletable, non-modifiable) interactive touch-reactive wallpaper.
- **Security Hardening:** `allowBackup="false"`, cleartext HTTP blocked, sandboxed WebView (`allowFileAccess = false`, external network blocked by default), R8 obfuscation, and `AppIntegrityGuard` signature verification.
