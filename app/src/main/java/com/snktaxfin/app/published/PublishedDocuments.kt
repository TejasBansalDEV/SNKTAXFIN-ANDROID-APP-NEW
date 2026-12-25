package com.snktaxfin.app.published

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream

/**
 * What clients see. Reads the public address of the storage, which needs no key, and keeps copies in [store] so that
 * documents seen once can be seen again offline. Everything here waits for the network or disk: never call it on the
 * main thread.
 */
class PublishedDocuments(private val store: File, private val address: String) {
    private val list = File(store, INDEX)

    /** Where a file is put for another app to open. The only folder that other apps can be given access to. */
    private val handover = File(store, "open")

    /** What was published last time, or null if it has never been read. */
    fun saved(): List<PublishedFile>? = if (list.exists()) runCatching { readIndex(list.readText()) }.getOrNull() else null

    /** What is published now. Copies of files that have gone are deleted. */
    @Throws(IOException::class)
    fun refresh(): List<PublishedFile> {
        // The public address is not known yet, so clients cannot be shown anything.
        if (address.isEmpty()) return emptyList()
        val text = get(INDEX) { it.readBytes().decodeToString() }
        val files = readIndex(text)
        store.mkdirs()
        list.writeText(text)
        val keep = files.map { File(store, it.file) } + list
        val yesterday = System.currentTimeMillis() - 24 * 60 * 60 * 1000
        store.listFiles().orEmpty()
            .filter { it !in keep && (it.extension != PART || it.lastModified() < yesterday) }
            .forEach { it.deleteRecursively() }
        return files
    }

    /** The file as stored, downloaded only the first time. A replaced file has a new name, so copies are never out of date. */
    @Throws(IOException::class)
    fun download(file: PublishedFile): File {
        val copy = File(store, file.file)
        if (copy.exists()) return copy
        store.mkdirs()
        val part = File.createTempFile("new", ".$PART", store)
        try {
            get(file.file) { input -> part.outputStream().use { input.copyTo(it) } }
            if (!part.renameTo(copy)) throw IOException("Could not save the file")
        } finally {
            part.delete()
        }
        return copy
    }

    /** A copy with its real name and type, for another app to open. */
    @Throws(IOException::class)
    fun forOtherApp(file: PublishedFile): File {
        val stored = download(file)
        handover.deleteRecursively()
        handover.mkdirs()
        val name = file.title.map { if (it.isLetterOrDigit() || it in " -_") it else '_' }.joinToString("").take(60).trim()
        val copy = File(handover, "${name.ifEmpty { "Document" }}.${file.ending}")
        if (file.opensHere) {
            stored.copyTo(copy)
        } else {
            ZipInputStream(stored.inputStream().buffered()).use { zip ->
                zip.nextEntry ?: throw IOException("Nothing inside")
                copy.outputStream().use { zip.copyTo(it) }
            }
        }
        return copy
    }

    private fun <T> get(name: String, use: (InputStream) -> T): T {
        val connection = URL(address + name).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            if (connection.responseCode != HttpURLConnection.HTTP_OK) throw IOException("Storage answered ${connection.responseCode}")
            return connection.inputStream.use(use)
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val PART = "part"
    }
}
