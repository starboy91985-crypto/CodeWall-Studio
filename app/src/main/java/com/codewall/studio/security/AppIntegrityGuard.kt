package com.codewall.studio.security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import com.codewall.studio.BuildConfig
import java.security.MessageDigest

object AppIntegrityGuard {

    private const val EXPECTED_RELEASE_PKG = "com.codewall.studio"
    private const val EXPECTED_DEBUG_PKG = "com.codewall.studio.debug"
    private const val RELEASE_CERT_SHA256 =
        "D67A1505A84A9239BD5F4EF640707852531EDC4F9F6B64F0F177CBF4C8ACB53B"

    data class IntegrityReport(
        val isPackageValid: Boolean,
        val isSignatureValid: Boolean,
        val isDebuggerAttached: Boolean
    ) {
        val isTrusted: Boolean
            get() = isPackageValid && isSignatureValid && (!isDebuggerAttached || BuildConfig.DEBUG)
    }

    fun verify(context: Context): IntegrityReport {
        val pkg = context.packageName
        val pkgValid = pkg == EXPECTED_RELEASE_PKG || (BuildConfig.DEBUG && pkg == EXPECTED_DEBUG_PKG)
        val sigValid = if (BuildConfig.DEBUG) {
            true
        } else {
            getSigningCertSha256(context).any { it.equals(RELEASE_CERT_SHA256, ignoreCase = true) }
        }
        val debuggerAttached = Debug.isDebuggerConnected() || Debug.waitingForDebugger()
        return IntegrityReport(
            isPackageValid = pkgValid,
            isSignatureValid = sigValid,
            isDebuggerAttached = debuggerAttached
        )
    }

    @Suppress("DEPRECATION")
    private fun getSigningCertSha256(context: Context): List<String> {
        return runCatching {
            val pm = context.packageManager
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                val signingInfo = info.signingInfo ?: return emptyList()
                if (signingInfo.hasMultipleSigners()) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo.signingCertificateHistory
                }
            } else {
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
            } ?: return emptyList()

            val md = MessageDigest.getInstance("SHA-256")
            signatures.map { sig ->
                md.digest(sig.toByteArray()).joinToString("") { "%02X".format(it) }
            }
        }.getOrDefault(emptyList())
    }
}
