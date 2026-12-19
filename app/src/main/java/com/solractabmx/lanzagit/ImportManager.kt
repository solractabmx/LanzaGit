package com.solractabmx.lanzagit

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.InputStream
import java.util.zip.ZipInputStream

data class ImportedFile(
    val relativePath: String,
    val sizeBytes: Long
)

data class ImportResult(
    val sourceName: String,
    val files: List<ImportedFile>,
    val totalBytes: Long,
    val stagingDirectory: File
)

object ImportManager {
    private const val MAX_FILES = 5_000
    private const val MAX_TOTAL_BYTES = 500L * 1024L * 1024L

    suspend fun importFolder(
        context: Context,
        resolver: ContentResolver,
        treeUri: Uri,
        cacheDirectory: File
    ): ImportResult = withContext(Dispatchers.IO) {
        val rootDocument = DocumentFile.fromTreeUri(context, treeUri)
            ?: throw IllegalArgumentException("No se pudo abrir la carpeta seleccionada.")
        val staging = prepareStaging(cacheDirectory)
        val tracker = Tracker(staging)

        fun visit(directory: DocumentFile, relativeParent: String) {
            val children = directory.listFiles().sortedBy { it.name.orEmpty().lowercase() }
            for (child in children) {
                val safeName = safeSegment(child.name ?: "archivo")
                val relative = if (relativeParent.isEmpty()) safeName else "$relativeParent/$safeName"
                if (child.isDirectory) {
                    val target = safeTarget(staging, relative)
                    if (!target.exists() && !target.mkdirs()) {
                        throw IllegalStateException("No se pudo crear la carpeta $relative")
                    }
                    visit(child, relative)
                } else if (child.isFile) {
                    val input = resolver.openInputStream(child.uri)
                        ?: throw IllegalStateException("No se pudo leer $relative")
                    input.use { stream ->
                        val target = safeTarget(staging, relative)
                        target.parentFile?.mkdirs()
                        BufferedInputStream(stream).use { buffered ->
                            BufferedOutputStream(target.outputStream()).use { output ->
                                tracker.copy(buffered, output)
                            }
                        }
                    }
                    tracker.addFile(relative, safeTarget(staging, relative).length())
                }
            }
        }

        visit(rootDocument, "")
        ImportResult(rootDocument.name ?: "Carpeta", tracker.files.toList(), tracker.totalBytes, staging)
    }

    suspend fun importZip(
        resolver: ContentResolver,
        zipUri: Uri,
        sourceName: String,
        cacheDirectory: File
    ): ImportResult = withContext(Dispatchers.IO) {
        val staging = prepareStaging(cacheDirectory)
        val tracker = Tracker(staging)
        val seen = mutableSetOf<String>()
        val input = resolver.openInputStream(zipUri)
            ?: throw IllegalStateException("No se pudo abrir el archivo ZIP.")

        input.use { raw ->
            ZipInputStream(BufferedInputStream(raw)).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    val relative = safeZipPath(entry.name)
                    if (relative.isNotEmpty()) {
                        val target = safeTarget(staging, relative)
                        if (entry.isDirectory) {
                            if (!target.exists() && !target.mkdirs()) {
                                throw IllegalStateException("No se pudo crear $relative")
                            }
                        } else {
                            if (!seen.add(relative)) {
                                throw IllegalArgumentException("El ZIP contiene una ruta duplicada: $relative")
                            }
                            target.parentFile?.mkdirs()
                            BufferedOutputStream(target.outputStream()).use { output ->
                                tracker.copy(zip, output)
                            }
                            tracker.addFile(relative, target.length())
                        }
                    }
                    zip.closeEntry()
                }
            }
        }

        if (tracker.files.isEmpty()) {
            throw IllegalArgumentException("El ZIP no contiene archivos.")
        }
        ImportResult(sourceName, tracker.files.toList(), tracker.totalBytes, staging)
    }

    private fun prepareStaging(cacheDirectory: File): File {
        val staging = File(cacheDirectory, "lanzagit_import")
        if (staging.exists()) staging.deleteRecursively()
        if (!staging.mkdirs()) throw IllegalStateException("No se pudo preparar el espacio temporal.")
        return staging
    }

    private fun safeSegment(value: String): String {
        val cleaned = value.replace("/", "_").replace("\\", "_").trim()
        if (cleaned.isBlank() || cleaned == "." || cleaned == "..") {
            throw IllegalArgumentException("Se encontró un nombre de archivo no válido.")
        }
        return cleaned
    }

    private fun safeZipPath(rawPath: String): String {
        val normalized = rawPath.replace("\\", "/")
        if (normalized.startsWith("/") || Regex("^[A-Za-z]:").containsMatchIn(normalized)) {
            throw IllegalArgumentException("El ZIP contiene una ruta absoluta no permitida.")
        }
        val segments = normalized.split("/")
        if (segments.any { it == ".." || it == "." }) {
            throw IllegalArgumentException("El ZIP contiene una ruta que intenta salir de la carpeta.")
        }
        return segments.filter { it.isNotBlank() }.joinToString("/") { safeSegment(it) }
    }

    private fun safeTarget(root: File, relativePath: String): File {
        val canonicalRoot = root.canonicalFile
        val target = File(canonicalRoot, relativePath).canonicalFile
        if (!target.path.startsWith(canonicalRoot.path + File.separator)) {
            throw IllegalArgumentException("Ruta de archivo fuera del área temporal.")
        }
        return target
    }

    private class Tracker(private val root: File) {
        val files = mutableListOf<ImportedFile>()
        var totalBytes: Long = 0
            private set

        fun copy(input: InputStream, output: java.io.OutputStream) {
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                totalBytes += count
                if (totalBytes > MAX_TOTAL_BYTES) {
                    throw IllegalArgumentException("La extracción supera el límite de 500 MB.")
                }
                output.write(buffer, 0, count)
            }
        }

        fun addFile(path: String, size: Long) {
            files.add(ImportedFile(path, size))
            if (files.size > MAX_FILES) {
                throw IllegalArgumentException("Se superó el límite de $MAX_FILES archivos.")
            }
        }
    }
}
