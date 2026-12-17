package com.abhishek.transcriptai.domain.model

/** A plain UTF-8 export. The selected prompt normally travels separately as the share message. */
data class TranscriptFile(val name: String, val contents: String, val message: String? = null) {
    companion object {
        // Conservative budget in UTF-16 code units. Avoid sending podcast-sized extras over Binder.
        const val INLINE_LIMIT = 16_000

        fun needsAttachment(text: String, prompt: String?): Boolean =
            text.length > INLINE_LIMIT - (prompt?.let { it.length + 2 } ?: 0)

        private fun cleanTitle(subtitle: SubtitleResult) =
            subtitle.videoTitle.orEmpty().replace(Regex("[\\p{Cc}\\s]+"), " ").trim()

        fun fileName(subtitle: SubtitleResult): String {
            val stem = cleanTitle(subtitle).replace(Regex("[^\\p{L}\\p{N} _.-]"), "_")
                .take(52).trimEnd { it.isHighSurrogate() }.trim(' ', '.', '_').ifEmpty { "Transcript" }
            val id = subtitle.videoId.filter { it.isLetterOrDigit() || it in "_-" }.take(16)
            return "$stem-$id.txt"
        }

        fun from(subtitle: SubtitleResult, timestamps: Boolean, prompt: String? = null): TranscriptFile {
            val title = cleanTitle(subtitle)
            val message = prompt?.takeIf { it.isNotBlank() && it.length <= INLINE_LIMIT }
            val contents = buildString {
                if (message == null && !prompt.isNullOrBlank()) appendLine(prompt).appendLine()
                if (title.isNotEmpty()) appendLine(title)
                appendLine("https://www.youtube.com/watch?v=${subtitle.videoId}").appendLine()
                append(subtitle.textFor(timestamps))
            }
            return TranscriptFile(fileName(subtitle), contents, message)
        }
    }
}
