package com.northfield.stemledger.data.ai

import android.content.Context
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.stemledger.domain.AiParseMode
import com.northfield.stemledger.domain.MoodboardSubstitutionResult
import com.northfield.stemledger.domain.ParsedInvoiceStem
import java.io.ByteArrayOutputStream
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class FloralAiRepository(
    private val context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun analyzeDocumentOrMoodboard(
        uri: Uri,
        mode: AiParseMode,
    ): MoodboardSubstitutionResult = withContext(Dispatchers.IO) {
        val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
        val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
            readBoundedBytes(stream)
        } ?: return@withContext fallbackResult(
            mode = mode,
            reason = "Could not open selected document; loaded studio preview stems instead.",
        )
        if (bytes.isEmpty()) {
            return@withContext fallbackResult(
                mode = mode,
                reason = "Selected file exceeded 8 MB limit; loaded studio preview stems instead.",
            )
        }

        if (FirebaseApp.getApps(context).isEmpty()) {
            return@withContext fallbackResult(
                mode = mode,
                reason = "Offline preview mode active (Firebase config unavailable in this build).",
            )
        }

        val prompt = when (mode) {
            AiParseMode.WHOLESALER_INVOICE ->
                """
                You are a wedding floral wholesaler invoice parser. Extract stem varieties, color tones
                (one of: IVORY, BLUSH, TERRACOTTA, EUCALYPTUS, SAGE, BURGUNDY, OCHRE, PLUM), bunch sizes
                (integer like 10, 12, 25, or 50), and wholesale bunch cost (USD number).
                Respond ONLY with valid JSON matching:
                {"mode":"WHOLESALER_INVOICE","summary":"short note","stems":[
                  {"name":"...","colorTone":"BLUSH","bunchSize":25,"wholesaleBunchCost":38.5,"notes":"..."}
                ]}
                """.trimIndent()

            AiParseMode.INSPIRATION_MOODBOARD ->
                """
                You are an expert wedding floral studio designer. Inspect this inspiration moodboard and
                suggest practical seasonal stem varieties with color tones (IVORY, BLUSH, TERRACOTTA,
                EUCALYPTUS, SAGE, BURGUNDY, OCHRE, PLUM), typical wholesale bunch sizes (10, 12, 25, 50),
                and estimated wholesale bunch prices (USD).
                Respond ONLY with valid JSON matching:
                {"mode":"INSPIRATION_MOODBOARD","summary":"palette summary","stems":[
                  {"name":"...","colorTone":"BLUSH","bunchSize":10,"wholesaleBunchCost":28.0,"notes":"sub note"}
                ]}
                """.trimIndent()
        }

        return@withContext runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel(modelName = MODEL_NAME)
            val response = model.generateContent(
                content {
                    inlineData(bytes, mimeType)
                    text(prompt)
                },
            )
            val rawText = response.text.orEmpty()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            json.decodeFromString<MoodboardSubstitutionResult>(rawText)
        }.getOrElse {
            fallbackResult(
                mode = mode,
                reason = "Gemini live call unavailable offline; generated deterministic studio preview.",
            )
        }
    }

    fun buildOfflinePreview(mode: AiParseMode): MoodboardSubstitutionResult {
        return fallbackResult(mode, "Studio sample preview (ready to add to stem catalog).")
    }

    private fun fallbackResult(
        mode: AiParseMode,
        reason: String,
    ): MoodboardSubstitutionResult {
        val stems = when (mode) {
            AiParseMode.WHOLESALER_INVOICE -> listOf(
                ParsedInvoiceStem(
                    name = "Sweet Pea 'Ivory Mist'",
                    colorTone = "IVORY",
                    bunchSize = 10,
                    wholesaleBunchCost = 22.0,
                    notes = "Imported invoice line #1",
                ),
                ParsedInvoiceStem(
                    name = "Majolica Spray Rose",
                    colorTone = "BLUSH",
                    bunchSize = 10,
                    wholesaleBunchCost = 24.5,
                    notes = "Imported invoice line #2",
                ),
                ParsedInvoiceStem(
                    name = "Seeded Eucalyptus",
                    colorTone = "EUCALYPTUS",
                    bunchSize = 10,
                    wholesaleBunchCost = 13.5,
                    notes = "Imported invoice line #3",
                ),
            )

            AiParseMode.INSPIRATION_MOODBOARD -> listOf(
                ParsedInvoiceStem(
                    name = "Koko Loko Garden Rose",
                    colorTone = "TERRACOTTA",
                    bunchSize = 12,
                    wholesaleBunchCost = 36.0,
                    notes = "Warm muted focal substitute",
                ),
                ParsedInvoiceStem(
                    name = "Butterfly Ranunculus 'Ariane'",
                    colorTone = "OCHRE",
                    bunchSize = 10,
                    wholesaleBunchCost = 29.0,
                    notes = "Airy movement stems",
                ),
                ParsedInvoiceStem(
                    name = "Gunni Eucalyptus",
                    colorTone = "SAGE",
                    bunchSize = 10,
                    wholesaleBunchCost = 15.0,
                    notes = "Cool matte foliage base",
                ),
            )
        }
        return MoodboardSubstitutionResult(
            mode = mode.name,
            summary = reason,
            stems = stems,
            isOfflinePreview = true,
        )
    }

    private fun readBoundedBytes(stream: InputStream): ByteArray {
        val buffer = ByteArray(8192)
        val out = ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read <= 0) break
            total += read
            if (total > MAX_FILE_BYTES) return ByteArray(0)
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    companion object {
        private const val MODEL_NAME = "gemini-2.5-flash"
        private const val MAX_FILE_BYTES = 8 * 1024 * 1024
    }
}
