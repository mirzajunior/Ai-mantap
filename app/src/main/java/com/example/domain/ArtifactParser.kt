package com.example.domain

sealed interface MessageSegment {
    data class TextSegment(val text: String) : MessageSegment
    data class ArtifactSegment(
        val title: String,
        val type: String,
        val htmlCode: String
    ) : MessageSegment
    data class BuildingArtifactSegment(
        val title: String,
        val type: String,
        val lineCount: Int
    ) : MessageSegment
}

data class ExtractedArtifact(
    val title: String,
    val type: String,
    val htmlCode: String
)

object ArtifactParser {
    private val OPEN_TAG_REGEX = Regex("""<artifact\b([^>]*)>""", RegexOption.IGNORE_CASE)
    private val ATTR_TITLE_REGEX = Regex("""title\s*=\s*"([^"]*)"""", RegexOption.IGNORE_CASE)
    private val ATTR_TYPE_REGEX = Regex("""type\s*=\s*"([^"]*)"""", RegexOption.IGNORE_CASE)
    private val HTML_FENCE_REGEX = Regex(
        """```html\s*\n([\s\S]*?)```""",
        setOf(RegexOption.IGNORE_CASE)
    )

    fun parseSegments(rawContent: String, isStreaming: Boolean = false): List<MessageSegment> {
        if (rawContent.isBlank()) return emptyList()

        val segments = mutableListOf<MessageSegment>()
        var cursor = 0

        while (cursor < rawContent.length) {
            val openMatch = OPEN_TAG_REGEX.find(rawContent, startIndex = cursor)
            if (openMatch == null) {
                val tail = rawContent.substring(cursor)
                if (tail.isNotBlank()) {
                    parseHtmlFencesInto(tail, isStreaming, segments)
                }
                break
            }

            if (openMatch.range.first > cursor) {
                val before = rawContent.substring(cursor, openMatch.range.first)
                if (before.isNotBlank()) {
                    parseHtmlFencesInto(before, false, segments)
                }
            }

            val attrs = openMatch.groupValues[1]
            val title = ATTR_TITLE_REGEX.find(attrs)?.groupValues?.get(1)?.trim()
                ?.takeIf { it.isNotEmpty() } ?: "Karya Interaktif"
            val rawType = ATTR_TYPE_REGEX.find(attrs)?.groupValues?.get(1)?.trim()?.lowercase()
                ?: "animation"
            val normalizedType = normalizeType(rawType)

            val contentStart = openMatch.range.last + 1
            val closeIndex = rawContent.indexOf("</artifact>", startIndex = contentStart, ignoreCase = true)

            if (closeIndex == -1) {
                val partialCode = rawContent.substring(contentStart)
                if (isStreaming) {
                    segments += MessageSegment.BuildingArtifactSegment(
                        title = title,
                        type = normalizedType,
                        lineCount = partialCode.lines().size
                    )
                } else {
                    val sanitized = sanitizeHtml(partialCode)
                    if (sanitized.isNotBlank()) {
                        segments += MessageSegment.ArtifactSegment(
                            title = title,
                            type = normalizedType,
                            htmlCode = sanitized
                        )
                    }
                }
                break
            } else {
                val code = sanitizeHtml(rawContent.substring(contentStart, closeIndex))
                if (code.isNotBlank()) {
                    segments += MessageSegment.ArtifactSegment(
                        title = title,
                        type = normalizedType,
                        htmlCode = code
                    )
                }
                cursor = closeIndex + "</artifact>".length
            }
        }

        return segments
    }

    private fun parseHtmlFencesInto(
        text: String,
        isStreaming: Boolean,
        out: MutableList<MessageSegment>
    ) {
        var cursor = 0
        for (match in HTML_FENCE_REGEX.findAll(text)) {
            if (match.range.first > cursor) {
                val prefix = text.substring(cursor, match.range.first).trim()
                if (prefix.isNotEmpty()) out += MessageSegment.TextSegment(prefix)
            }
            val html = sanitizeHtml(match.groupValues[1])
            if (html.contains("<canvas", ignoreCase = true) ||
                html.contains("<svg", ignoreCase = true) ||
                html.contains("<script", ignoreCase = true)
            ) {
                val guessedType = when {
                    html.contains("score", ignoreCase = true) ||
                        html.contains("gameover", ignoreCase = true) -> "game"
                    html.contains("<svg", ignoreCase = true) &&
                        !html.contains("requestAnimationFrame", ignoreCase = true) -> "diagram"
                    else -> "animation"
                }
                out += MessageSegment.ArtifactSegment(
                    title = when (guessedType) {
                        "game" -> "Game Interaktif"
                        "diagram" -> "Diagram Interaktif"
                        else -> "Animasi Interaktif"
                    },
                    type = guessedType,
                    htmlCode = html
                )
            } else {
                out += MessageSegment.TextSegment(match.value)
            }
            cursor = match.range.last + 1
        }
        if (cursor < text.length) {
            val remaining = text.substring(cursor)
            val openFenceIdx = remaining.indexOf("```html", ignoreCase = true)
            if (isStreaming && openFenceIdx != -1) {
                val beforeFence = remaining.substring(0, openFenceIdx).trim()
                if (beforeFence.isNotEmpty()) out += MessageSegment.TextSegment(beforeFence)
                val partialHtml = remaining.substring(openFenceIdx + 7)
                out += MessageSegment.BuildingArtifactSegment(
                    title = "Karya Interaktif",
                    type = "animation",
                    lineCount = partialHtml.lines().size
                )
            } else {
                val trimmed = remaining.trim()
                if (trimmed.isNotEmpty()) out += MessageSegment.TextSegment(trimmed)
            }
        }
    }

    fun extractCompletedArtifacts(rawContent: String): List<ExtractedArtifact> {
        return parseSegments(rawContent, isStreaming = false)
            .filterIsInstance<MessageSegment.ArtifactSegment>()
            .map { ExtractedArtifact(title = it.title, type = it.type, htmlCode = it.htmlCode) }
    }

    private fun normalizeType(rawType: String): String = when {
        "game" in rawType -> "game"
        "android" in rawType || "apk" in rawType -> "android"
        "diagram" in rawType || "slide" in rawType || "chart" in rawType -> "diagram"
        "ui" in rawType || "app" in rawType || "tool" in rawType || "sim" in rawType -> "ui"
        else -> "animation"
    }

    private fun sanitizeHtml(raw: String): String {
        var cleaned = raw.trim()
        if (cleaned.startsWith("```html", ignoreCase = true)) {
            cleaned = cleaned.removePrefix("```html").removePrefix("```HTML").trim()
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.removePrefix("```").trim()
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.removeSuffix("```").trim()
        }
        return cleaned
    }
}
