package com.abhishek.transcriptai.domain.model

import org.junit.Assert.*
import org.junit.Test

class TranscriptFileTest {
    private val subtitle = SubtitleResult(
        videoId = "abcdefgh-_1",
        videoTitle = "Interview / Part 2",
        text = "café 🌎",
        timestampedText = "1:02:03 café 🌎"
    )

    @Test fun boundaryIncludesPromptAndSeparator() {
        val text = "a".repeat(TranscriptFile.INLINE_LIMIT)
        assertFalse(TranscriptFile.needsAttachment(text, null))
        assertTrue(TranscriptFile.needsAttachment(text + "b", null))
        assertFalse(TranscriptFile.needsAttachment(text.drop(3), "Q"))
        assertTrue(TranscriptFile.needsAttachment(text.drop(2), "Q"))
    }

    @Test fun preservesLongUnicodeTranscriptAndKeepsPromptSeparate() {
        val text = "café 🌎 東京\n".repeat(100_000) + "END"
        val file = TranscriptFile.from(subtitle.copy(text = text), false, "Critique")
        assertEquals("Critique", file.message)
        assertEquals("Interview / Part 2\nhttps://www.youtube.com/watch?v=abcdefgh-_1\n\n$text",
            file.contents.toByteArray(Charsets.UTF_8).toString(Charsets.UTF_8))
    }

    @Test fun usesSelectedTimestampsOrPlainTextFallback() {
        val file = TranscriptFile.from(subtitle, true)
        assertNull(file.message)
        assertTrue(file.contents.endsWith("\n\n1:02:03 café 🌎"))
        val fallback = TranscriptFile.from(subtitle.copy(timestampedText = ""), true)
        assertTrue(fallback.contents.endsWith("\n\ncafé 🌎"))
    }

    @Test fun oversizedPromptIsPreservedOnlyInFile() {
        val prompt = "p".repeat(TranscriptFile.INLINE_LIMIT + 1)
        val file = TranscriptFile.from(subtitle, false, prompt)
        assertNull(file.message)
        assertTrue(file.contents.startsWith("$prompt\n\nInterview"))
        assertTrue(file.contents.endsWith(subtitle.text))
    }

    @Test fun fileNamesAreBoundedAndSafe() {
        assertEquals("Transcript-abcdefgh-_1.txt", TranscriptFile.fileName(subtitle.copy(videoTitle = null)))
        val name = TranscriptFile.fileName(subtitle.copy(videoTitle = "../?\n" + "曲".repeat(300)))
        assertFalse(name.contains('/'))
        assertFalse(name.contains('\n'))
        assertTrue(name.toByteArray().size < 255)
        assertTrue(name.endsWith("-abcdefgh-_1.txt"))
    }
}
