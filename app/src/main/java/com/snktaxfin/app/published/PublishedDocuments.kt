package com.snktaxfin.app.published

import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.util.zip.ZipInputStream

/**
 * What clients see. Reads the public address of the storage, which needs no key, and keeps copies in [store] so that
 * documents seen once can be seen again offline. Everything here waits for the network or disk: never call it on the
 * main thread.
 */
class PublishedDocuments(private val store: File, private val source: Source) {
    private val list = File(store, INDEX)

    /** Where a file is put for another app to open. The only folder that other apps can be given access to. */
    private val handover = File(store, "open")

    /** How often everything here was forgotten. Work that began before the last time must not leave anything behind. */
    private var times = 0
    private var forgotten = false

    /** What was published last time, or null if it has never been read. */
    fun saved(): List<PublishedFile>? = if (list.exists()) runCatching { readIndex(list.readText()) }.getOrNull() else null

    /** What is published now. Copies of files that have gone are deleted. [FileNotFoundException] if there is no list at all. */
    @Throws(IOException::class)
    fun refresh(): List<PublishedFile> {
        val begun = now()
        val text = source.text(INDEX) ?: throw FileNotFoundException(INDEX)
        val files = readIndex(text)
        return unlessForgottenSince(begun) {
            forgotten = false
            store.mkdirs()
            list.writeText(text)
            val keep = files.map { File(store, it.file) } + list
            val yesterday = System.currentTimeMillis() - 24 * 60 * 60 * 1000
            store.listFiles().orEmpty()
                .filter { it !in keep && (it.extension != PART || it.lastModified() < yesterday) }
                .forEach { it.deleteRecursively() }
            files
        }
    }

    /** The file as stored, downloaded only the first time. A replaced file has a new name, so copies are never out of date. */
    @Throws(IOException::class)
    fun download(file: PublishedFile): File {
        val copy = File(store, file.file)
        val begun = now()
        val part = unlessForgottenSince(begun) {
            if (forgotten) throw FileNotFoundException(file.file)
            if (copy.exists()) return copy
            store.mkdirs()
            File.createTempFile("new", ".$PART", store)
        }
        try {
            if (!part.outputStream().use { source.read(file.file, it) }) throw FileNotFoundException(file.file)
            unlessForgottenSince(begun) { if (!part.renameTo(copy)) throw IOException("Could not save the file") }
        } finally {
            part.delete()
        }
        return copy
    }

    /** A copy with its real name and type, for another app to open. */
    @Throws(IOException::class)
    fun forOtherApp(file: PublishedFile): File {
        val begun = now()
        val stored = download(file)
        val name = file.title.map { if (it.isLetterOrDigit() || it in " -_") it else '_' }.joinToString("").take(60).trim()
        val copy = File(handover, "${name.ifEmpty { "Document" }}.${file.ending}")
        unlessForgottenSince(begun) {
            handover.deleteRecursively()
            handover.mkdirs()
            if (file.opensHere) {
                stored.copyTo(copy)
            } else {
                ZipInputStream(stored.inputStream().buffered()).use { zip ->
                    zip.nextEntry ?: throw IOException("Nothing inside")
                    copy.outputStream().use { zip.copyTo(it) }
                }
            }
        }
        return copy
    }

    /** Deletes every copy on this phone, and stops anything still loading from being saved. Only [refresh] brings documents back. */
    @Synchronized
    fun forget() {
        times++
        forgotten = true
        store.deleteRecursively()
    }

    @Synchronized
    private fun now() = times

    private inline fun <T> unlessForgottenSince(begun: Int, save: () -> T): T = synchronized(this) {
        if (times != begun) throw FileNotFoundException("Forgotten")
        save()
    }

    private companion object {
        const val PART = "part"
    }
}
