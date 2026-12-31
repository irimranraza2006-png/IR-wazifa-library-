package com.example.util

import android.content.Context
import android.util.Log
import org.tukaani.xz.XZInputStream
import java.io.BufferedInputStream
import java.io.FileNotFoundException
import java.io.InputStream
import java.util.zip.GZIPInputStream

/**
 * Transparently opens plain, GZIP (.gz), or XZ/LZMA (.xz) streams and assets
 * using header magic bytes so compressed JSON bundles require zero duplication.
 */
object CompressedStreamHelper {
    private const val TAG = "CompressedStreamHelper"
    private const val BUFFER_BYTES = 64 * 1024

    fun openDecompressedStream(rawStream: InputStream, bufferSize: Int = BUFFER_BYTES): InputStream {
        val buffered = BufferedInputStream(rawStream, bufferSize)
        buffered.mark(8)
        val header = ByteArray(6)
        var readCount = 0
        while (readCount < header.size) {
            val n = buffered.read(header, readCount, header.size - readCount)
            if (n <= 0) break
            readCount += n
        }
        buffered.reset()

        // XZ magic bytes: FD 37 7A 58 5A 00
        val isXz = readCount >= 6 &&
            header[0] == 0xFD.toByte() &&
            header[1] == 0x37.toByte() &&
            header[2] == 0x7A.toByte() &&
            header[3] == 0x58.toByte() &&
            header[4] == 0x5A.toByte() &&
            header[5] == 0x00.toByte()
        if (isXz) {
            return BufferedInputStream(XZInputStream(buffered), bufferSize)
        }

        // GZIP magic bytes: 1F 8B
        val isGzip = readCount >= 2 &&
            header[0] == 0x1F.toByte() &&
            header[1] == 0x8B.toByte()
        if (isGzip) {
            return BufferedInputStream(GZIPInputStream(buffered, bufferSize), bufferSize)
        }

        return buffered
    }

    /**
     * Opens the first available asset matching [basePath] with preference order:
     * `<basePath>.xz`, `<basePath>.gz`, `<basePath>`.
     */
    fun openAssetStream(context: Context, basePath: String): InputStream {
        val normalized = basePath
            .removeSuffix(".xz")
            .removeSuffix(".gz")
        val candidates = listOf("$normalized.xz", "$normalized.gz", normalized)
        var lastError: FileNotFoundException? = null
        for (path in candidates) {
            try {
                return openDecompressedStream(context.assets.open(path))
            } catch (e: FileNotFoundException) {
                lastError = e
            }
        }
        throw lastError ?: FileNotFoundException("Asset not found: $normalized(.xz|.gz)")
    }

    /**
     * Reads UTF-8 text from the first available asset matching [basePath]
     * checking `.xz`, `.gz`, then plain file.
     */
    fun openAssetText(context: Context, basePath: String): String? {
        return runCatching {
            openAssetStream(context, basePath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.onFailure { err ->
            Log.w(TAG, "Failed to read asset $basePath(.xz|.gz)", err)
        }.getOrNull()
    }
}
