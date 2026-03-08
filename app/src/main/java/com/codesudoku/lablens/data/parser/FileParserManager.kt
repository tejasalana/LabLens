package com.codesudoku.lablens.data.parser

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class FileParserManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    /**
     * Returns extracted raw text from every page of the file (PDF or image).
     */
    suspend fun extractText(uri: Uri): String {
        val mimeType = context.contentResolver.getType(uri) ?: ""
        val isPdf = mimeType == "application/pdf" ||
                uri.lastPathSegment?.lowercase()?.endsWith(".pdf") == true

        val bitmaps: List<Bitmap> = withContext(Dispatchers.IO) {
            if (isPdf) renderPdfToBitmaps(uri) else listOf(loadImageBitmap(uri))
        }

        // ML Kit must be called from a non-IO context; use Default dispatcher
        val texts = withContext(Dispatchers.Default) {
            bitmaps.map { bitmap -> runOcr(bitmap) }
        }
        withContext(Dispatchers.IO) { bitmaps.forEach { it.recycle() } }
        return texts.joinToString("\n")
    }

    /** Retrieve the display name of the file. */
    fun getFileName(uri: Uri): String {
        var name = "report"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && idx >= 0) name = cursor.getString(idx)
        }
        return name
    }

    // ── private helpers ──────────────────────────────────────────────────────

    private fun renderPdfToBitmaps(uri: Uri): List<Bitmap> {
        val bitmaps = mutableListOf<Bitmap>()
        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                for (i in 0 until renderer.pageCount) {
                    renderer.openPage(i).use { page ->
                        val scale = 3f  // 3x for better OCR accuracy on lab reports
                        val width = (page.width * scale).toInt()
                        val height = (page.height * scale).toInt()
                        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        // Fill white background before rendering
                        Canvas(bitmap).drawColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                        bitmaps.add(bitmap)
                    }
                }
            }
        }
        return bitmaps
    }

    private fun loadImageBitmap(uri: Uri): Bitmap {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: error("Cannot open URI: $uri")
        return inputStream.use { android.graphics.BitmapFactory.decodeStream(it) }
            ?: error("Cannot decode bitmap from URI: $uri")
    }

    private suspend fun runOcr(bitmap: Bitmap): String =
        suspendCancellableCoroutine { cont ->
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(image)
                .addOnSuccessListener { result -> cont.resume(result.text) }
                .addOnFailureListener { e -> cont.resumeWithException(e) }
        }
}
