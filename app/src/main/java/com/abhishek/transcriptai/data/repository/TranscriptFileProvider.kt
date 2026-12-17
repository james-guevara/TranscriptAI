package com.abhishek.transcriptai.data.repository

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.abhishek.transcriptai.domain.model.TranscriptFile
import java.io.File
import java.util.concurrent.TimeUnit

class TranscriptFileProvider : FileProvider()

/** Call off the main thread. A fresh file keeps concurrent grants independent. */
internal fun transcriptIntent(context: Context, transcript: TranscriptFile): Intent {
    val directory = File(context.cacheDir, "transcript-shares")
    directory.mkdirs()
    val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
    directory.listFiles()?.filter { it.isFile && it.lastModified() < cutoff }?.forEach { it.delete() }
    val file = File.createTempFile("transcript-", ".txt", directory)
    try {
        file.writeText(transcript.contents, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.transcripts", file, transcript.name
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(transcript.name, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            transcript.message?.let { putExtra(Intent.EXTRA_TEXT, it) }
        }
    } catch (e: Exception) {
        file.delete()
        throw e
    }
}
