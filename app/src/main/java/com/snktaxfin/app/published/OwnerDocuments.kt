package com.snktaxfin.app.published

import android.content.Context
import com.snktaxfin.app.content.Business
import java.io.File
import java.io.IOException
import java.util.UUID

/** What the owner can do once signed in. Each change is on every client's phone the next time the page is opened. */
class OwnerDocuments(private val storage: Storage, val practice: Boolean, private val scratch: File) {

    @Throws(IOException::class)
    fun list(): List<PublishedFile> = storage.text(INDEX)?.let(::readIndex).orEmpty()

    @Throws(IOException::class)
    fun add(file: ReadyFile) {
        val new = upload(file, file.title)
        change(new.file) { it + new }
    }

    /** Keeps the title and the place in the list. */
    @Throws(IOException::class)
    fun replace(old: PublishedFile, file: ReadyFile) {
        val new = upload(file, old.title)
        change(new.file) { files -> files.map { if (it.file == old.file) new else it } }
        storage.delete(old.file)
    }

    @Throws(IOException::class)
    fun rename(file: PublishedFile, title: String) = change { files -> files.map { if (it.file == file.file) it.copy(title = title) else it } }

    /** Off the list first, so that clients are never offered a file that has gone. */
    @Throws(IOException::class)
    fun remove(file: PublishedFile) {
        change { files -> files.filter { it.file != file.file } }
        storage.delete(file.file)
    }

    private fun upload(file: ReadyFile, title: String): PublishedFile {
        val new = PublishedFile("${UUID.randomUUID()}.${file.ending}", title, file.content.length())
        storage.write(new.file, file.type, file.content)
        return new
    }

    /** If the list cannot be saved, [uploaded] would be a file that nobody can see or delete, so it is taken away again. */
    private fun change(uploaded: String? = null, edit: (List<PublishedFile>) -> List<PublishedFile>) {
        try {
            storage.writeText(INDEX, writeIndex(edit(list())), scratch)
        } catch (e: IOException) {
            if (uploaded != null) runCatching { storage.delete(uploaded) }
            throw e
        }
    }
}

/** Everything the app keeps for its owner: documents for everyone, documents for one client, and the ways into both. */
class Documents(private val folder: File, address: String, private val server: String = "https://api.dbbyte.com") {
    private val public = PublicAddress(address)
    private val practice = PracticeStorage(File(folder, "practice"))
    val published = PublishedDocuments(File(folder, "published"), public)
    val scratch = File(folder, "owner")

    /** Only on the owner's phone, in the app's private storage, which is never backed up. */
    private val key = File(folder, "owner-key")

    /** Made from the client's code, so that it is typed only once. Only on that client's phone. */
    private val secret = File(folder, "client-secret")

    /** Null until the owner has signed in on this phone. */
    fun owner(): OwnerDocuments? = if (key.exists()) OwnerDocuments(Dbbyte(key.readText(), server), practice = false, scratch) else null

    @Throws(IOException::class)
    fun signIn(typed: String): OwnerDocuments {
        val storage = Dbbyte(typed, server)
        storage.check()
        folder.mkdirs()
        key.writeText(typed)
        return OwnerDocuments(storage, practice = false, scratch)
    }

    fun signOut() {
        key.delete()
    }

    fun practise() = OwnerDocuments(practice, practice = true, scratch)

    /** Null until the owner has signed in on this phone. */
    fun clients(): Clients? = if (key.exists()) key.readText().let { Clients(Dbbyte(it, server), it, practice = false, scratch) } else null

    fun practiseClients() = Clients(practice, "practice", practice = true, scratch)

    /** Null until a client has entered a code on this phone. */
    fun client(): PublishedDocuments? = if (secret.exists()) clientsFolder(Secret.ofHex(secret.readText())) else null

    /** [java.io.FileNotFoundException] if the code opens nothing. */
    @Throws(IOException::class)
    fun openWith(code: String): PublishedDocuments {
        val typed = Secret.ofCode(code)
        val documents = clientsFolder(typed)
        documents.refresh()
        secret.writeText(typed.hex)
        return documents
    }

    /** Leaves nothing of the client's on this phone. */
    fun closeClient() {
        client()?.forget()
        secret.delete()
    }

    /** Looks at what was practised on this phone too, so that a practice code can be tried. */
    private fun clientsFolder(secret: Secret) = PublishedDocuments(
        File(folder, "client"),
        LockedSource({ name, to -> practice.read(name, to) || public.read(name, to) }, File(folder, "client-work"), secret),
    )

    companion object {
        fun of(context: Context) = Documents(context.filesDir, Business.DOCUMENTS_ADDRESS)
    }
}
