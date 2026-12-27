package com.codewall.studio.runtime

enum class CodeType(
    val displayName: String,
    val shortLabel: String,
    val fileExtension: String
) {
    SINGLE_HTML("Single-File HTML", "HTML", "html"),
    SPLIT_WEB("Web Project (HTML/CSS/JS)", "Web", "html"),
    PURE_CSS("Pure CSS Art", "CSS", "css"),
    PYTHON("Offline Python", "Python", "py"),
    GLSL_SHADER("GLSL Shader", "GLSL", "glsl");

    companion object {
        fun fromName(name: String?): CodeType {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: SINGLE_HTML
        }
    }
}
