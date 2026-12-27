package com.codewall.studio.data.remote

import android.util.Base64
import com.codewall.studio.data.local.WallpaperProjectEntity
import com.codewall.studio.runtime.CodeType
import com.codewall.studio.update.AppUpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

data class GlanceAdItem(
    val title: String,
    val subtitle: String,
    val badge: String = "GLANCE • TOUCH LOCKED"
)

data class RemoteSyncResult(
    val updateInfo: AppUpdateInfo?,
    val dailyWallpapers: List<WallpaperProjectEntity>,
    val glanceAds: List<GlanceAdItem>
)

object RemoteFeedSync {

    private const val FEED_URL =
        "https://raw.githubusercontent.com/starboy91985-crypto/CodeWall-Studio/meta-sync/sync.dat"

    // 32-byte AES-256 key reconstructed via XOR mask (matches encrypt_feed.py in private vault)
    private val KEY_PART_A = byteArrayOf(
        0x73, 0x74, 0x61, 0x72, 0x62, 0x6f, 0x79, 0x7a,
        0x69, 0x6e, 0x64, 0x5f, 0x63, 0x6f, 0x64, 0x65
    )
    private val KEY_PART_B = byteArrayOf(
        0x77, 0x61, 0x6c, 0x6c, 0x5f, 0x32, 0x30, 0x32,
        0x36, 0x5f, 0x76, 0x61, 0x75, 0x6c, 0x74, 0x21
    )
    private const val KEY_MASK = 0x1A

    private fun deriveAesKey(): ByteArray {
        val raw = ByteArray(32)
        for (i in 0 until 16) {
            raw[i] = (KEY_PART_A[i].toInt() xor KEY_MASK).toByte()
            raw[16 + i] = (KEY_PART_B[i].toInt() xor KEY_MASK).toByte()
        }
        return raw
    }

    suspend fun fetchAndDecrypt(currentVersionCode: Int): Result<RemoteSyncResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(FEED_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    useCaches = false
                }
                conn.connect()
                if (conn.responseCode !in 200..299) {
                    error("Feed HTTP ${conn.responseCode}")
                }
                val encoded = conn.inputStream.bufferedReader().use { it.readText() }.trim()
                conn.disconnect()

                val payload = Base64.decode(encoded, Base64.DEFAULT)
                require(payload.size > 28) { "Invalid encrypted payload" }

                val iv = payload.copyOfRange(0, 12)
                val cipherBytes = payload.copyOfRange(12, payload.size)

                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(
                    Cipher.DECRYPT_MODE,
                    SecretKeySpec(deriveAesKey(), "AES"),
                    GCMParameterSpec(128, iv)
                )
                val jsonText = String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
                parseSyncJson(jsonText, currentVersionCode)
            }
        }

    private fun parseSyncJson(jsonText: String, currentVersionCode: Int): RemoteSyncResult {
        val root = JSONObject(jsonText)

        val updateObj = root.optJSONObject("update")
        val updateInfo = if (updateObj != null) {
            val code = updateObj.optInt("versionCode", currentVersionCode)
            val url = updateObj.optString("apkUrl", "")
            if (code > currentVersionCode && url.isNotBlank()) {
                AppUpdateInfo(
                    latestVersionCode = code,
                    latestVersionName = updateObj.optString("versionName", "$code"),
                    changelog = updateObj.optString("changelog", "New features and daily wallpapers."),
                    downloadUrl = url
                )
            } else {
                null
            }
        } else {
            null
        }

        val wallpapers = mutableListOf<WallpaperProjectEntity>()
        val wpArr = root.optJSONArray("dailyWallpapers")
        if (wpArr != null) {
            val now = System.currentTimeMillis()
            for (i in 0 until wpArr.length()) {
                val obj = wpArr.optJSONObject(i) ?: continue
                val title = obj.optString("title", "").trim()
                if (title.isEmpty()) continue
                wallpapers.add(
                    WallpaperProjectEntity(
                        title = title,
                        codeType = CodeType.fromName(obj.optString("codeType", "SINGLE_HTML")).name,
                        htmlCode = obj.optString("htmlCode", ""),
                        cssCode = obj.optString("cssCode", ""),
                        jsCode = obj.optString("jsCode", ""),
                        pythonCode = obj.optString("pythonCode", ""),
                        glslCode = obj.optString("glslCode", ""),
                        targetFps = obj.optInt("targetFps", 60),
                        touchEnabled = obj.optBoolean("touchEnabled", true),
                        allowNetwork = false,
                        isStarter = true,
                        isLocked = obj.optBoolean("isLocked", false),
                        updatedAt = now + (wpArr.length() - i)
                    )
                )
            }
        }

        val ads = mutableListOf<GlanceAdItem>()
        val adsArr = root.optJSONArray("glanceAds")
        if (adsArr != null) {
            for (i in 0 until adsArr.length()) {
                val obj = adsArr.optJSONObject(i) ?: continue
                ads.add(
                    GlanceAdItem(
                        title = obj.optString("title", "CodeWall Studio Pro"),
                        subtitle = obj.optString("subtitle", "Touch-locked Glance card • Zero accidental clicks"),
                        badge = obj.optString("badge", "GLANCE • LOCKED")
                    )
                )
            }
        }

        return RemoteSyncResult(
            updateInfo = updateInfo,
            dailyWallpapers = wallpapers,
            glanceAds = ads
        )
    }

    fun defaultGlanceAds(): List<GlanceAdItem> = listOf(
        GlanceAdItem(
            title = "starboyzind Creator Spotlight",
            subtitle = "Daily animated code wallpapers • Touch-locked ad banner prevents accidental taps",
            badge = "GLANCE • TOUCH LOCKED"
        )
    )
}
