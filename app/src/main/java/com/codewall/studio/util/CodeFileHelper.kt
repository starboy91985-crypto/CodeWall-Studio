package com.codewall.studio.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.codewall.studio.data.local.WallpaperProjectEntity
import com.codewall.studio.runtime.CodeType
import java.io.File

data class ImportedCodeFile(
    val title: String,
    val codeType: CodeType,
    val content: String
)

object CodeFileHelper {

    fun readFromUri(context: Context, uri: Uri): Result<ImportedCodeFile> = runCatching {
        val displayName = resolveFileName(context, uri) ?: "imported_wallpaper.html"
        val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: error("Unable to read selected file")
        val ext = displayName.substringAfterLast('.', "").lowercase()
        val codeType = when (ext) {
            "py" -> CodeType.PYTHON
            "css" -> CodeType.PURE_CSS
            "js" -> CodeType.SPLIT_WEB
            "glsl", "frag" -> CodeType.GLSL_SHADER
            else -> CodeType.SINGLE_HTML
        }
        val title = displayName.substringBeforeLast('.').ifBlank { "Imported Wallpaper" }
        ImportedCodeFile(title = title, codeType = codeType, content = text)
    }

    fun shareProjectCode(context: Context, project: WallpaperProjectEntity): Result<Unit> = runCatching {
        val type = CodeType.fromName(project.codeType)
        val (ext, content) = when (type) {
            CodeType.PYTHON -> "py" to project.pythonCode
            CodeType.PURE_CSS -> "css" to project.cssCode
            CodeType.GLSL_SHADER -> "glsl" to project.glslCode
            CodeType.SPLIT_WEB -> "html" to buildString {
                appendLine("<!-- ${project.title} -->")
                appendLine("<style>\n${project.cssCode}\n</style>")
                appendLine(project.htmlCode)
                appendLine("<script>\n${project.jsCode}\n</script>")
            }
            CodeType.SINGLE_HTML -> "html" to project.htmlCode
        }

        val safeName = project.title.replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank { "codewall" }
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(exportDir, "$safeName.$ext")
        outFile.writeText(content)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            this.type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${project.title} ($ext)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export Wallpaper Code").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun resolveFileName(context: Context, uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    }
}
