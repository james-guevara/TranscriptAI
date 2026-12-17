package com.abhishek.transcriptai

import android.content.Intent
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.abhishek.transcriptai.data.repository.transcriptIntent
import com.abhishek.transcriptai.domain.model.TranscriptFile
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TranscriptSharingTest {
    @Suppress("DEPRECATION")
    @Test fun streamHasReadGrantAndDoesNotInlineTranscript() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val text = "long podcast 🌎\n".repeat(100_000) + "END"
        val intent = transcriptIntent(context, TranscriptFile("Episode.txt", text, "Review"))
        val uri = requireNotNull(intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
        assertEquals(Intent.ACTION_SEND, intent.action)
        assertEquals("content", uri.scheme)
        assertEquals("${context.packageName}.transcripts", uri.authority)
        assertEquals("text/plain", intent.type)
        assertEquals("Review", intent.getStringExtra(Intent.EXTRA_TEXT))
        assertEquals(uri, intent.clipData?.getItemAt(0)?.uri)
        assertTrue(intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertEquals(0, intent.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        val second = transcriptIntent(context, TranscriptFile("Episode.txt", "another"))
        assertNotEquals(uri, second.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
        assertFalse(second.hasExtra(Intent.EXTRA_TEXT))
        assertEquals(text, context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() })
    }
}
