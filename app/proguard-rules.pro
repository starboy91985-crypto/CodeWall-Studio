# Keep JavascriptInterface methods for WebView bridge
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

-keep class com.codewall.studio.runtime.** { *; }
-keep class com.codewall.studio.wallpaper.** { *; }

# Keep WallpaperService
-keep public class * extends android.service.wallpaper.WallpaperService

# Keep Room entities and DAOs
-keep class com.codewall.studio.data.local.** { *; }
-keep class com.codewall.studio.data.remote.** { *; }
-keep class com.codewall.studio.update.** { *; }
-keep class com.codewall.studio.worker.** { *; }
-dontwarn androidx.room.**
