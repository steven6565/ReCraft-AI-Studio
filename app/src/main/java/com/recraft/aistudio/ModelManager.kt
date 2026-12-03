package com.recraft.aistudio

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext

data class ModelSpec(
    val id: String,
    val label: String,
    val language: String,
    val url: String,
    val sizeMb: Int,
    val sha256: String,
    val credit: String
)

class ModelManager(private val context: Context) {
    val specs = listOf(
        ModelSpec(
            id = "sherpa-onnx-nemo-parakeet-tdt-0.6b-v2-int8",
            label = "Parakeet TDT 0.6B v2",
            language = "English",
            url = "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/" +
                "sherpa-onnx-nemo-parakeet-tdt-0.6b-v2-int8.tar.bz2",
            sizeMb = 480,
            sha256 = "",
            credit = "NVIDIA Parakeet TDT 0.6B v2, CC-BY-4.0"
        ),
        ModelSpec(
            id = "sherpa-onnx-nemo-fastconformer-ar-int8",
            label = "FastConformer Arabic",
            language = "Arabic",
            url = "https://huggingface.co/madwezza/peakcut-arabic-speech/resolve/" +
                "3ae1fba562d68ce5299ea32659e5973cf464e034/" +
                "sherpa-onnx-nemo-fastconformer-ar-int8.tar.bz2",
            sizeMb = 107,
            sha256 = "033ac7d886b3a4f04f66f3b8959456d7f4aa28ad4dae9da96a9cc716448efff9",
            credit = "NVIDIA FastConformer Arabic, CC-BY-4.0"
        )
    )

    fun folder(spec: ModelSpec) = File(context.filesDir, "models/${spec.id}")
    fun archive(spec: ModelSpec) = File(context.filesDir, "models/${spec.id}.tar.bz2.part")

    fun installedSize(spec: ModelSpec): Long =
        folder(spec).walkTopDown().filter { it.isFile }.sumOf { it.length() }

    fun totalInstalledSize(): Long = specs.sumOf { installedSize(it) }

    fun isInstalled(spec: ModelSpec): Boolean = validate(spec).first

    /** Mirrors PeakCut's fetch_model.ready(): tokens.txt plus encoder/decoder/joiner ONNX files. */
    fun validate(spec: ModelSpec): Pair<Boolean, String> {
        val dir = folder(spec)
        if (!dir.isDirectory) return false to "Not installed"
        val files = dir.listFiles() ?: emptyArray()
        val names = files.map { it.name }
        val missing = buildList {
            if (!names.contains("tokens.txt")) add("tokens.txt")
            for (part in listOf("encoder", "decoder", "joiner")) {
                if (names.none { it.startsWith(part) && it.endsWith(".onnx") }) add("$part*.onnx")
            }
        }
        return if (missing.isEmpty()) {
            true to "Installed and complete"
        } else {
            false to "Incomplete — missing ${missing.joinToString()}"
        }
    }

    fun delete(spec: ModelSpec): Boolean {
        archive(spec).delete()
        return folder(spec).deleteRecursively()
    }

    suspend fun download(
        spec: ModelSpec,
        onProgress: (Float, String) -> Unit
    ) = withContext(Dispatchers.IO) {
        val base = File(context.filesDir, "models").apply { mkdirs() }
        val free = base.usableSpace
        val needed = spec.sizeMb.toLong() * 1024L * 1024L * 2L
        if (free in 1 until needed) {
            error("Not enough free storage. Need about ${needed / 1024 / 1024} MB, have ${free / 1024 / 1024} MB")
        }
        val part = archive(spec)
        val existing = if (part.exists()) part.length() else 0L
        val connection = (URL(spec.url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 30_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "ReCraft-AI-Studio/1.5")
            if (existing > 0) setRequestProperty("Range", "bytes=$existing-")
        }
        connection.connect()
        try {
            val code = connection.responseCode
            val append = code == HttpURLConnection.HTTP_PARTIAL
            if (code !in 200..299) error("Download server returned HTTP $code")
            val total = connection.contentLengthLong.takeIf { it > 0 }
                ?.plus(if (append) existing else 0L)
                ?: (spec.sizeMb * 1024L * 1024L)
            var written = if (append) existing else 0L
            if (!append && part.exists()) part.delete()
            connection.inputStream.use { input ->
                FileOutputStream(part, append).use { output ->
                    val buffer = ByteArray(256 * 1024)
                    while (true) {
                        coroutineContext.ensureActive()
                        val n = input.read(buffer)
                        if (n <= 0) break
                        output.write(buffer, 0, n)
                        written += n
                        val fraction = (written.toFloat() / total.coerceAtLeast(1L)).coerceIn(0f, 0.98f)
                        onProgress(fraction, "Downloading ${(fraction * 100).toInt()}%")
                    }
                }
            }
        } finally {
            connection.disconnect()
        }
        if (spec.sha256.isNotBlank()) {
            onProgress(0.985f, "Checking SHA-256")
            val digest = MessageDigest.getInstance("SHA-256")
            part.inputStream().use { input ->
                val buffer = ByteArray(1024 * 1024)
                while (true) {
                    coroutineContext.ensureActive()
                    val n = input.read(buffer)
                    if (n <= 0) break
                    digest.update(buffer, 0, n)
                }
            }
            val actual = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xFF) }
            if (!actual.equals(spec.sha256, ignoreCase = true)) {
                part.delete()
                error("Checksum mismatch. Expected ${spec.sha256}, got $actual")
            }
        }
        onProgress(0.99f, "Unpacking model")
        val unpacking = File(base, "${spec.id}.unpacking").apply {
            deleteRecursively()
            mkdirs()
        }
        try {
            TarArchiveInputStream(BZip2CompressorInputStream(part.inputStream().buffered())).use { tar ->
                var entry = tar.nextEntry
                while (entry != null) {
                    coroutineContext.ensureActive()
                    val target = File(unpacking, entry.name)
                    if (!target.canonicalPath.startsWith(unpacking.canonicalPath + File.separator)) {
                        throw SecurityException("Unsafe archive entry: ${entry.name}")
                    }
                    if (entry.isDirectory) {
                        target.mkdirs()
                    } else {
                        target.parentFile?.mkdirs()
                        target.outputStream().use { out -> tar.copyTo(out) }
                    }
                    entry = tar.nextEntry
                }
            }
            val extracted = unpacking.listFiles()
                ?.firstOrNull { it.isDirectory && it.name == spec.id }
                ?: unpacking.listFiles()?.firstOrNull { it.isDirectory }
                ?: error("Archive did not contain a model folder")
            folder(spec).deleteRecursively()
            if (!extracted.renameTo(folder(spec))) {
                extracted.copyRecursively(folder(spec), overwrite = true)
            }
            part.delete()
            val check = validate(spec)
            if (!check.first) error(check.second)
            onProgress(1f, "Model ready")
        } finally {
            unpacking.deleteRecursively()
        }
    }
}
