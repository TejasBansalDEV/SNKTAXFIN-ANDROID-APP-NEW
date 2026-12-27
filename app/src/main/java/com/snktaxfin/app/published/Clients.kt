package com.snktaxfin.app.published

import java.io.File
import java.io.IOException
import java.util.UUID
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Someone with documents of their own. [old] codes have been replaced, but still need their files deleted. */
data class Client(val id: String, val name: String, val code: String, val old: List<String> = emptyList())

/** The list of clients, locked with the owner's key. It has a name of its own, so that a list locked with an earlier key is noticed. */
private const val CLIENTS = "clients$ZIP"

/** The owner's clients and their codes. Each client's documents are locked with that client's code. */
class Clients(private val storage: Storage, key: String, val practice: Boolean, private val scratch: File) {
    private val book = book(key)
    private val secrets = HashMap<String, Secret>()

    /**
     * In order of name. Also finishes switching off old codes, if that was cut short. [WrongSecret] if the list was
     * locked with another key.
     */
    @Throws(IOException::class)
    fun list(): List<Client> {
        val waiting = read().filter { it.old.isNotEmpty() }
        waiting.forEach { client ->
            try {
                client.old.forEach(::clear)
                change { all -> all.map { if (it.id == client.id) it.copy(old = it.old - client.old.toSet()) else it } }
            } catch (_: IOException) {
                // Still on the list as old, so the owner is told, and it is tried again next time.
            }
        }
        return read().sortedBy { it.name.lowercase() }
    }

    fun documents(client: Client) = OwnerDocuments(folder(client.code), practice, scratch)

    /** The code works at once, before there are any documents. The list goes first, so that no file is ever left without an owner. */
    @Throws(IOException::class)
    fun add(name: String): Client {
        val new = Client(UUID.randomUUID().toString(), name, Code.make())
        change { it + new }
        folder(new.code).writeText(INDEX, writeIndex(emptyList()), scratch)
        return new
    }

    @Throws(IOException::class)
    fun rename(client: Client, name: String) = change { all -> all.map { if (it.id == client.id) it.copy(name = name) else it } }

    /**
     * Locks everything again with a new code. The new code counts as one to clear away until every file is there, so if
     * this is cut short the client keeps the old code and all documents. [list] then switches the unused code off.
     */
    @Throws(IOException::class)
    fun newCode(client: Client) {
        val code = Code.make()
        val files = documents(client).list()
        change { all -> all.map { if (it.id == client.id) it.copy(old = it.old + code) else it } }
        val from = folder(client.code)
        val to = folder(code)
        to.writeText(INDEX, writeIndex(files), scratch)
        files.forEach { file ->
            scratch.temporary { copy ->
                if (copy.outputStream().use { from.read(file.file, it) }) to.write(file.file, "", copy)
            }
        }
        change { all -> all.map { if (it.id == client.id) it.copy(code = code, old = it.old - code + client.code) else it } }
    }

    /** The client goes off the list last, so if this is cut short it can be tried again. */
    @Throws(IOException::class)
    fun remove(client: Client) {
        (client.old + client.code).forEach(::clear)
        change { all -> all.filter { it.id != client.id } }
    }

    /** Brings over a list that was locked with an [earlier] key, which need not work any more. */
    @Throws(IOException::class)
    fun bringOver(earlier: String) = book.writeText(CLIENTS, book(earlier).text(CLIENTS) ?: writeClients(emptyList()), scratch)

    /** For when the earlier key is lost. The codes already given out keep working, but can no longer be managed here. */
    @Throws(IOException::class)
    fun startAgain() = book.writeText(CLIENTS, writeClients(emptyList()), scratch)

    /** The list of files goes last: without it, the rest could not be found again. */
    private fun clear(code: String) {
        val folder = folder(code)
        folder.text(INDEX)?.let(::readIndex).orEmpty().forEach { folder.delete(it.file) }
        folder.delete(INDEX)
    }

    private fun read() = book.text(CLIENTS)?.let(::readClients).orEmpty()

    private fun change(edit: (List<Client>) -> List<Client>) = book.writeText(CLIENTS, writeClients(edit(read())), scratch)

    private fun book(key: String) = LockedStorage(storage, scratch, Secret.ofKey(key), CLIENTS)

    private fun folder(code: String) = LockedStorage(storage, scratch, synchronized(secrets) { secrets.getOrPut(code) { Secret.ofCode(code) } })
}

private fun writeClients(clients: List<Client>): String {
    val all = JSONArray()
    clients.forEach { all.put(JSONObject().put("id", it.id).put("name", it.name).put("code", it.code).put("old", JSONArray(it.old))) }
    return JSONObject().put("clients", all).toString()
}

private fun readClients(text: String): List<Client> = try {
    val all = JSONObject(text).getJSONArray("clients")
    List(all.length()) { all.getJSONObject(it) }.map {
        val old = it.getJSONArray("old")
        Client(it.getString("id"), it.getString("name"), it.getString("code"), List(old.length(), old::getString))
    }
} catch (e: JSONException) {
    throw IOException(e)
}
