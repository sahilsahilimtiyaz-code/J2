package com.jarvis.assistant.brain

import dev.ffmpegkit.llama.Llama
import dev.ffmpegkit.llama.LlamaConfig
import dev.ffmpegkit.llama.LlamaModel
import java.io.File
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Real on-device GGUF inference engine backed by native ARM64 `llama.cpp`
 * (`dev.ffmpegkit-maintained:llama-android`).
 *
 * Key engineering safeguards for mobile hardware (Samsung Galaxy A54):
 * - Caches a single active [LlamaModel] handle so subsequent turns answer quickly
 *   without reloading hundreds of megabytes of weights from flash storage.
 * - Uses adaptive CPU thread counts (2–4 threads) to prevent thermal throttling
 *   and battery drain.
 * - Releases native memory cleanly on model switch or Android `onTrimMemory`.
 * - Fails gracefully if native libraries are unavailable (e.g. JVM unit tests or
 *   non-ARM64 emulators), allowing [LocalLlmProvider] to fall back cleanly.
 */
object OnDeviceGgufEngine {

    private val mutex = Mutex()

    @Volatile
    private var loadedModelPath: String? = null

    @Volatile
    private var loadedModel: LlamaModel? = null

    @Volatile
    private var loadedThreads: Int = 0

    @Volatile
    private var loadedTemperature: Float = -1f

    @Volatile
    private var nativeUnavailable: Boolean = false

    internal data class ModelSamplingProfile(
        val temperature: Float,
        val topP: Float,
        val topK: Int,
        val maxTokensCap: Int,
    )

    internal fun isUltraSmallModel(modelId: String, fileName: String = ""): Boolean {
        val combined = "$modelId $fileName".lowercase()
        return combined.contains("350m") ||
            combined.contains("0.5b") ||
            combined.contains("0_5b") ||
            combined.contains("lfm2_5_350m")
    }

    internal fun samplingProfileForModel(modelId: String, fileName: String = ""): ModelSamplingProfile {
        return if (isUltraSmallModel(modelId, fileName)) {
            // Liquid AI recommends ~0.1–0.2 temperature for LFM2.5-350M so tiny models stay
            // grounded and avoid drifting into fictional personas or hallucination spirals.
            ModelSamplingProfile(
                temperature = 0.15f,
                topP = 0.80f,
                topK = 24,
                maxTokensCap = 160,
            )
        } else {
            ModelSamplingProfile(
                temperature = 0.25f,
                topP = 0.85f,
                topK = 28,
                maxTokensCap = 288,
            )
        }
    }

    fun isModelLoaded(): Boolean = loadedModel?.isLoaded == true

    fun loadedPath(): String? = loadedModelPath

    /**
     * Generates a natural conversational reply directly from the downloaded `.gguf`
     * file on-device. Returns `null` if native inference is unavailable or fails.
     */
    suspend fun generateReply(
        modelFile: File,
        systemPrompt: String,
        userPrompt: String,
        maxTokens: Int = 256,
        threads: Int = 4,
        contextSize: Int = 2048,
        modelId: String = "",
    ): String? {
        if (nativeUnavailable || !modelFile.exists() || !modelFile.isFile) {
            return null
        }

        val safeThreads = threads.coerceIn(1, 4)
        val safeContext = contextSize.coerceIn(1024, 4096)
        val cleanPrompt = userPrompt.trim()
        if (cleanPrompt.isBlank()) return null

        val profile = samplingProfileForModel(modelId, modelFile.name)
        val effectiveMaxTokens = maxTokens.coerceIn(48, profile.maxTokensCap)

        val effectiveSystem = if (isThinkingModel(modelId, modelFile.name) &&
            !systemPrompt.contains("/no_think")
        ) {
            if (systemPrompt.isBlank()) "/no_think" else "$systemPrompt\n/no_think"
        } else {
            systemPrompt
        }

        return mutex.withLock {
            if (nativeUnavailable) return@withLock null
            try {
                val model = ensureModelLoadedLocked(
                    modelFile = modelFile,
                    threads = safeThreads,
                    contextSize = safeContext,
                    profile = profile,
                ) ?: return@withLock null

                val result = Llama.complete(
                    model = model,
                    prompt = cleanPrompt,
                    systemPrompt = effectiveSystem,
                    maxTokens = effectiveMaxTokens,
                )
                result.text.trim().takeIf { it.isNotBlank() }
            } catch (e: UnsatisfiedLinkError) {
                nativeUnavailable = true
                null
            } catch (e: NoClassDefFoundError) {
                nativeUnavailable = true
                null
            } catch (e: Throwable) {
                // If inference failed because the handle became stale or low-RAM, release it cleanly
                releaseModelLocked()
                null
            }
        }
    }

    internal fun isThinkingModel(modelId: String, fileName: String = ""): Boolean {
        val combined = "$modelId $fileName".lowercase()
        return combined.contains("qwen3") ||
            combined.contains("deepseek-r1") ||
            combined.contains("qwq") ||
            combined.contains("thinking")
    }

    /**
     * Builds a compact, positive natural-language system prompt optimized for small
     * 350M–1.7B quantized GGUF models.
     *
     * Key design rules for tiny models:
     * - Avoids negative-priming tokens ("Python", "JSON", "code", "syntax") when prose
     *   is expected, because tiny models attend to forbidden token names by association.
     * - Avoids roleplay/identity-confusion triggers ("British butler", "Octavian",
     *   "Address the user as sir") inside the neural prompt, because 350M models conflate
     *   them into calling themselves "Sir Octavian" or "a British Army Officer" and
     *   inventing a human age. Creator/Jarvis identity is answered deterministically.
     */
    fun buildCompactLocalSystemPrompt(
        ownerName: String,
        ownerTitle: String,
        activeModeName: String,
        memoryHighlights: List<String>,
        userAskedForCode: Boolean,
        priorTurnHint: String = "",
    ): String = buildString {
        append("You are Jarvis, an AI assistant on the user's Android phone. ")
        if (ownerName.isNotBlank() && !ownerName.equals("Octavian", ignoreCase = true)) {
            append("The user's name is $ownerName. ")
        }
        if (activeModeName.isNotBlank() && !activeModeName.equals("Standard", ignoreCase = true) &&
            !activeModeName.equals("Default", ignoreCase = true)
        ) {
            append("Active mode: $activeModeName. ")
        }
        if (userAskedForCode) {
            append("Answer accurately and concisely, providing clean working examples only where asked. ")
        } else {
            append(
                "Reply directly, factually, and concisely in 1 to 3 short sentences of clear conversational English prose. " +
                    "Stay calm, helpful, and grounded. If a message is unclear, briefly ask what the user means. ",
            )
        }
        if (memoryHighlights.isNotEmpty()) {
            val safeHighlights = memoryHighlights
                .filterNot { it.contains("Octavian", ignoreCase = true) }
                .take(3)
            if (safeHighlights.isNotEmpty()) {
                append("User context: ")
                append(safeHighlights.joinToString("; "))
                append(". ")
            }
        }
        if (priorTurnHint.isNotBlank()) {
            append(priorTurnHint.trim())
        }
    }.trim()

    /** Releases any loaded GGUF weights from native RAM (called on memory pressure or model switch). */
    suspend fun release() {
        mutex.withLock {
            releaseModelLocked()
        }
    }

    /** Best-effort non-blocking release for synchronous Android lifecycle callbacks like `onTrimMemory`. */
    fun releaseBestEffort() {
        val current = loadedModel ?: return
        loadedModel = null
        loadedModelPath = null
        loadedThreads = 0
        loadedTemperature = -1f
        runCatching { Llama.releaseModel(current) }
    }

    private suspend fun ensureModelLoadedLocked(
        modelFile: File,
        threads: Int,
        contextSize: Int,
        profile: ModelSamplingProfile,
    ): LlamaModel? {
        val path = modelFile.absolutePath
        val existing = loadedModel
        if (existing != null &&
            existing.isLoaded &&
            loadedModelPath == path &&
            loadedThreads == threads &&
            loadedTemperature == profile.temperature
        ) {
            return existing
        }

        releaseModelLocked()

        val config = LlamaConfig(
            contextSize = contextSize,
            threads = threads,
            gpuLayers = 0,
            temperature = profile.temperature,
            topP = profile.topP,
            topK = profile.topK,
            seed = -1,
        )
        val loaded = Llama.loadModel(modelPath = path, config = config)
        loadedModel = loaded
        loadedModelPath = path
        loadedThreads = threads
        loadedTemperature = profile.temperature
        return loaded
    }

    private fun releaseModelLocked() {
        val current = loadedModel
        loadedModel = null
        loadedModelPath = null
        loadedThreads = 0
        loadedTemperature = -1f
        if (current != null) {
            runCatching { Llama.releaseModel(current) }
        }
    }
}
