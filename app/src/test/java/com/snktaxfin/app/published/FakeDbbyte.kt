package com.snktaxfin.app.published

import java.io.InputStream
import java.net.ServerSocket
import java.net.Socket
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/** Stands in for dbbyte.com on this computer. Its answers, and the types it refuses, are what the real one gave in December 2026. */
class FakeDbbyte : AutoCloseable {
    val files = ConcurrentHashMap<String, ByteArray>()

    /** Every request received, such as "GET /public/documents.json". */
    val asked: MutableList<String> = Collections.synchronizedList(mutableListOf<String>())

    @Volatile var up = true

    /** Requests starting with this fail, as if the connection were lost. */
    @Volatile var broken: String? = null
    @Volatile var key = "dbk_right"

    /** How many more requests are answered before the connection is lost. */
    val left = AtomicInteger(Int.MAX_VALUE)

    /** Whether the request that is cut off still did its work, so only its answer was lost. */
    @Volatile var lastOneArrives = false

    private val socket = ServerSocket(0)
    val server = "http://127.0.0.1:${socket.localPort}"
    val address = "$server/public/"

    init {
        thread(isDaemon = true) {
            while (!socket.isClosed) {
                val caller = runCatching { socket.accept() }.getOrNull() ?: break
                thread(isDaemon = true) { runCatching { caller.use(::answer) } }
            }
        }
    }

    private fun answer(caller: Socket) {
        val input = caller.getInputStream().buffered()
        val lines = generateSequence { input.line() }.takeWhile { it.isNotEmpty() }.toList()
        if (lines.isEmpty()) return
        val headers = lines.drop(1).associate { it.substringBefore(":").lowercase() to it.substringAfter(":").trim() }
        val body = input.readNBytes(headers["content-length"]?.toInt() ?: 0)
        val (method, path) = lines.first().split(" ")
        asked += "$method $path"
        val still = left.getAndDecrement()
        val (code, answer) = when {
            still < 0 || still == 0 && !lastOneArrives -> 500 to ByteArray(0)
            !up || broken?.let { "$method $path".startsWith(it) } == true -> 500 to ByteArray(0)
            path.startsWith("/public/") -> found(path.removePrefix("/public/"))
            headers["authorization"] != "Bearer $key" -> 401 to """{"error":"Invalid or revoked API key"}""".toByteArray()
            path == "$BUCKET/list?limit=1" -> 200 to """{"files":[]}""".toByteArray()
            path.startsWith("$BUCKET/download/") -> found(path.substringAfterLast('/'))
            path == "$BUCKET/upload?overwrite=true" -> upload(body)
            method == "DELETE" -> if (files.remove(path.substringAfterLast('/')) == null) 404 to ByteArray(0) else OK
            path == "/purge" -> OK
            else -> 404 to ByteArray(0)
        }.let { if (still == 0) 500 to ByteArray(0) else it }
        caller.getOutputStream().apply {
            write("HTTP/1.1 $code X\r\nContent-Length: ${answer.size}\r\nConnection: close\r\n\r\n".toByteArray())
            write(answer)
            flush()
        }
    }

    private fun found(name: String) = files[name]?.let { 200 to it } ?: (404 to """{"error":"File not found"}""".toByteArray())

    private fun upload(body: ByteArray): Pair<Int, ByteArray> {
        // One character for each byte, so that positions match.
        val text = String(body, Charsets.ISO_8859_1)
        val type = Regex("Content-Type: (.*)\r\n").find(text)!!.groupValues[1]
        if (type !in TAKEN) return 400 to """{"error":"File type $type is not allowed"}""".toByteArray()
        val from = text.indexOf("\r\n\r\n") + 4
        files[Regex("filename=\"(.*)\"").find(text)!!.groupValues[1]] = body.copyOfRange(from, text.lastIndexOf("\r\n--"))
        return OK
    }

    private fun InputStream.line(): String? {
        val text = StringBuilder()
        while (true) {
            val next = read()
            if (next < 0) return null
            if (next == '\n'.code) return text.toString().trimEnd('\r')
            text.append(next.toChar())
        }
    }

    override fun close() = socket.close()

    private companion object {
        const val BUCKET = "/storage/snktaxfin-documents"
        val OK = 200 to """{"success":true}""".toByteArray()
        val TAKEN = setOf("image/jpeg", "application/pdf", "application/zip", "application/json")
    }
}
