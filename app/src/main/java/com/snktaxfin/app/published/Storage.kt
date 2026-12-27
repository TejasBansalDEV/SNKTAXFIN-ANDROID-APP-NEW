package com.snktaxfin.app.published

import com.snktaxfin.app.content.Business
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.net.HttpRetryException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/** Somewhere files can be read from. It waits for the network or disk. */
fun interface Source {
    /** Copies the file into [to]. False only when there is certainly no such file, never because of a failure. */
    @Throws(IOException::class)
    fun read(name: String, to: OutputStream): Boolean
}

fun Source.text(name: String): String? = ByteArrayOutputStream().let { if (read(name, it)) it.toByteArray().decodeToString() else null }

/** Where the owner's documents are kept. */
interface Storage : Source {
    @Throws(IOException::class)
    fun write(name: String, type: String, content: File)

    @Throws(IOException::class)
    fun delete(name: String)
}

class KeyRefused : IOException("The key was not accepted")

/** The owner's bucket at dbbyte.com. The [key] is the owner's own and is typed in on the owner's phone: it is never in the app. */
class Dbbyte(private val key: String, private val server: String, private val bucket: String = Business.DOCUMENTS_BUCKET) : Storage {

    /** Fails with [KeyRefused] unless the key can open this bucket. */
    @Throws(IOException::class)
    fun check() = ask("GET", "/storage/$bucket/list?limit=1") { expect(it) }

    override fun read(name: String, to: OutputStream) = ask("GET", "/storage/$bucket/download/$name") {
        if (it.responseCode == HttpURLConnection.HTTP_NOT_FOUND) return@ask false
        expect(it)
        it.inputStream.use { body -> body.copyTo(to) }
        true
    }

    override fun write(name: String, type: String, content: File) {
        val line = "\r\n"
        val edge = "snk-${System.nanoTime()}"
        val before = "--$edge${line}Content-Disposition: form-data; name=\"file\"; filename=\"$name\"${line}Content-Type: $type$line$line"
        val after = "$line--$edge--$line"
        send("POST", "/storage/$bucket/upload?overwrite=true", "multipart/form-data; boundary=$edge", before.length + content.length() + after.length) { out ->
            out.write(before.toByteArray())
            content.inputStream().use { it.copyTo(out) }
            out.write(after.toByteArray())
        }
        forget(name)
    }

    override fun delete(name: String) {
        ask("DELETE", "/storage/$bucket/delete/$name") { if (it.responseCode != HttpURLConnection.HTTP_NOT_FOUND) expect(it) }
    }

    /**
     * Clients are served saved copies for up to a day unless we ask for the old one to be dropped, so ask more than once
     * if needed. The change itself is already made, so failing here must not undo it.
     */
    private fun forget(name: String) {
        val request = JSONObject().put("slug", bucket).put("scope", "file").put("path", name).toString().toByteArray()
        repeat(3) {
            if (runCatching { send("POST", "/purge", "application/json", request.size.toLong()) { it.write(request) } }.isSuccess) return
        }
    }

    private fun send(method: String, path: String, type: String, length: Long, body: (OutputStream) -> Unit) = ask(method, path) {
        it.doOutput = true
        it.setRequestProperty("Content-Type", type)
        it.setFixedLengthStreamingMode(length)
        it.outputStream.use(body)
        expect(it)
    }

    private fun expect(connection: HttpURLConnection) {
        when (val code = connection.responseCode) {
            in 200..299 -> Unit
            HttpURLConnection.HTTP_UNAUTHORIZED, HttpURLConnection.HTTP_FORBIDDEN -> throw KeyRefused()
            else -> throw IOException("Storage answered $code")
        }
    }

    private fun <T> ask(method: String, path: String, use: (HttpURLConnection) -> T): T {
        val connection = URL(server + path).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 15_000
            connection.readTimeout = 60_000
            connection.setRequestProperty("Authorization", "Bearer $key")
            return use(connection)
        } catch (e: HttpRetryException) {
            // How a refused key shows itself while a file is being sent.
            throw if (e.responseCode() == HttpURLConnection.HTTP_UNAUTHORIZED) KeyRefused() else e
        } finally {
            connection.disconnect()
        }
    }
}

/** The bucket as every phone sees it, without a key. */
class PublicAddress(private val address: String) : Source {
    override fun read(name: String, to: OutputStream): Boolean {
        val connection = URL(address + name).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> connection.inputStream.use { it.copyTo(to) }
                HttpURLConnection.HTTP_NOT_FOUND -> return false
                else -> throw IOException("Storage answered $code")
            }
            return true
        } finally {
            connection.disconnect()
        }
    }
}

/** For learning how it works. Everything stays in a folder on this phone. */
class PracticeStorage(private val folder: File) : Storage {
    override fun read(name: String, to: OutputStream): Boolean {
        val file = File(folder, name)
        if (file.exists()) file.inputStream().use { it.copyTo(to) } else return false
        return true
    }
    override fun write(name: String, type: String, content: File) {
        content.copyTo(File(folder, name), overwrite = true)
    }
    override fun delete(name: String) {
        File(folder, name).delete()
    }
}
