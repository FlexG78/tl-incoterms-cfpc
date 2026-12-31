package sn.cfpc.tlincoterms.native

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object OcrEngine {
    suspend fun recognizeFromUri(context: Context, uri: Uri): String {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return suspendCancellableCoroutine { cont ->
            recognizer.process(image)
                .addOnSuccessListener { result ->
                    recognizer.close()
                    val cleaned = cleanOcrText(result.text)
                    cont.resume(cleaned.ifBlank { "Aucun texte détecté sur cette image." })
                }
                .addOnFailureListener { e ->
                    recognizer.close()
                    cont.resumeWithException(e)
                }
        }
    }

    suspend fun recognizeFromUris(context: Context, uris: List<Uri>): String {
        if (uris.isEmpty()) return ""
        val parts = mutableListOf<String>()
        uris.forEachIndexed { index, uri ->
            val text = recognizeFromUri(context, uri)
            if (uris.size > 1) {
                parts.add("--- Page ${index + 1} ---\n$text")
            } else {
                parts.add(text)
            }
        }
        return parts.joinToString("\n\n").trim()
    }

    private fun cleanOcrText(raw: String): String {
        return raw
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .lines()
            .joinToString("\n") { it.trimEnd() }
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }
}
