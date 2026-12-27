package com.snktaxfin.app.published

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ClientsTest {
    @get:Rule val temporary = TemporaryFolder()
    private val service = FakeDbbyte()
    private val owner by lazy { phone("owner").apply { signIn("dbk_right") } }
    private val clients get() = owner.clients()!!

    @After fun stop() = service.close()

    private fun phone(name: String) = Documents(File(temporary.root, name), service.address, service.server)

    private fun pdf(title: String, text: String = "bytes of $title") =
        ReadyFile(temporary.newFile().apply { writeText(text) }, title, "pdf", "application/pdf")

    /** What someone with this code sees on a phone that has never been used. */
    private fun seenWith(code: String): Map<String, String> {
        val folder = phone("fresh-${System.nanoTime()}").openWith(code)
        return folder.saved()!!.associate { it.title to folder.download(it).readText() }
    }

    private fun works(code: String) = try {
        seenWith(code)
        true
    } catch (_: FileNotFoundException) {
        false
    }

    @Test fun `a code can be typed in any way that a person might`() {
        assertEquals("K7QFM2XP9RTD", Code.read(" k7qf-m2xp 9rtd\n"))
        assertEquals("K7QF-M2XP-9RTD", Code.shown("K7QFM2XP9RTD"))
        listOf("", "K7QF", "K7QF-M2XP-9RTDD", "K7QF-M2XP-9RT0", "K7QF-M2XP-9RTI").forEach { assertNull(it, Code.read(it)) }
        val made = List(2000) { Code.make() }
        assertEquals(2000, made.toSet().size)
        made.forEach { assertEquals(it, Code.read(Code.shown(it))) }
        assertEquals("every letter is used", 31, made.joinToString("").toSet().size)
    }

    @Test fun `files of every size lock and unlock, and any change is noticed`() {
        val secret = Secret.ofKey("a key")
        fun lock(bytes: ByteArray) = ByteArrayOutputStream().also { secret.lock("a", bytes.inputStream(), it) }.toByteArray()
        fun unlock(bytes: ByteArray, name: String = "a", with: Secret = secret) =
            ByteArrayOutputStream().also { with.unlock(name, bytes.inputStream(), it) }.toByteArray()
        val piece = 64 * 1024
        listOf(0, 1, piece - 1, piece, piece + 1, 3 * piece, 3 * piece + 5).forEach { size ->
            val bytes = ByteArray(size) { (it * 31).toByte() }
            val locked = lock(bytes)
            assertArrayEquals("$size", bytes, unlock(locked))
            assertFalse("never the same twice", locked.contentEquals(lock(bytes)))
            val cuts = listOf(0, 10, 32, 48, 32 + piece + 16, 32 + 2 * (piece + 16), locked.size - 1).filter { it < locked.size }
            cuts.forEach { assertThrows("$size cut at $it", WrongSecret::class.java) { unlock(locked.copyOf(it)) } }
            listOf(0, 32, locked.size - 1).forEach { at ->
                val changed = locked.copyOf().also { it[at] = (it[at] + 1).toByte() }
                assertThrows("$size changed at $at", WrongSecret::class.java) { unlock(changed) }
            }
            assertThrows(WrongSecret::class.java) { unlock(locked, name = "b") }
            assertThrows(WrongSecret::class.java) { unlock(locked, with = Secret.ofKey("another key")) }
        }
    }

    @Test fun `each client sees only their own documents`() {
        val asha = clients.add("Asha")
        val ravi = clients.add("Ravi")
        assertEquals("the code works before there are documents", emptyMap<String, String>(), seenWith(asha.code))
        clients.documents(asha).add(pdf("Invoice 12"))
        clients.documents(ravi).add(pdf("GST return"))
        clients.documents(ravi).add(pdf("Invoice 13"))
        assertEquals(mapOf("Invoice 12" to "bytes of Invoice 12"), seenWith(asha.code))
        assertEquals(setOf("GST return", "Invoice 13"), seenWith(ravi.code).keys)
        assertEquals(listOf("Asha", "Ravi"), clients.list().map { it.name })
        assertEquals("nothing reaches the public page", emptyList<PublishedFile>(), owner.owner()!!.list())
    }

    @Test fun `nothing readable reaches the storage service`() {
        val asha = clients.add("Asha Verma")
        clients.documents(asha).add(pdf("Invoice 12", "PAN ABCDE1234F"))
        clients.rename(asha, "Asha V")
        assertEquals("the list of clients, a list of documents and a document", 3, service.files.size)
        service.files.forEach { (name, bytes) ->
            assertTrue(name, name == "clients.zip" || Regex("[0-9a-f]{32}\\.zip").matches(name))
            val text = String(bytes, Charsets.ISO_8859_1)
            listOf("Asha", "Invoice", "ABCDE1234F", asha.code, Code.shown(asha.code), "documents", ".pdf").forEach { assertFalse("$it in $name", it in text) }
        }
    }

    @Test fun `a wrong code opens nothing and is not remembered`() {
        clients.add("Asha")
        val phone = phone("client")
        assertThrows(FileNotFoundException::class.java) { phone.openWith(Code.make()) }
        assertNull(phone.client())
        service.up = false
        val failure = assertThrows(IOException::class.java) { phone.openWith(Code.make()) }
        assertFalse("no internet is not a wrong code", failure is FileNotFoundException)
    }

    @Test fun `the code is remembered, documents open offline, and closing leaves nothing on the phone`() {
        val asha = clients.add("Asha")
        clients.documents(asha).add(pdf("Invoice 12"))
        val phone = phone("client")
        phone.openWith(asha.code).let { it.download(it.saved()!!.single()) }
        service.up = false
        val again = phone("client").client()!!
        assertEquals("bytes of Invoice 12", again.download(again.saved()!!.single()).readText())
        phone.closeClient()
        assertNull(phone.client())
        assertEquals(emptyList<File>(), File(temporary.root, "client").walk().filter { it.isFile }.toList())
    }

    /** Closes the folder at the worst moment: after the storage has answered, and before the answer is saved. */
    @Test fun `closing while something is loading leaves nothing on the phone`() {
        val store = File(temporary.root, "closing")
        val file = PublishedFile("123e4567-e89b-12d3-a456-426614174000.pdf", "Invoice 12", 5)
        var during = {}
        val folder = PublishedDocuments(store) { name, to ->
            to.write((if (name == INDEX) writeIndex(listOf(file)) else "bytes").toByteArray())
            during()
            true
        }
        listOf<() -> Unit>({ folder.refresh() }, { folder.download(file) }, { folder.forOtherApp(file) }).forEach { load ->
            during = {}
            folder.refresh()
            during = { folder.forget() }
            assertThrows(FileNotFoundException::class.java) { load() }
            assertFalse(store.exists())
        }
        during = {}
        assertThrows("nothing loads after closing", FileNotFoundException::class.java) { folder.download(file) }
        assertFalse(store.exists())
        folder.refresh()
        assertEquals("until the code is seen to work again", "bytes", folder.download(file).readText())
    }

    @Test fun `closing reaches the folder that a page is already showing`() {
        val asha = clients.add("Asha")
        clients.documents(asha).add(pdf("Invoice 12"))
        val phone = phone("client")
        val shown = phone.openWith(asha.code)
        val file = shown.saved()!!.single()
        assertTrue(phone.client() === shown)
        phone.closeClient()
        assertThrows(FileNotFoundException::class.java) { shown.download(file) }
        assertEquals(emptyList<File>(), File(temporary.root, "client").walk().filter { it.isFile }.toList())
        assertEquals("the code can be entered again", 1, phone.openWith(asha.code).saved()!!.size)
    }

    @Test fun `a new code opens the same documents and the old one stops`() {
        val asha = clients.add("Asha")
        clients.documents(asha).add(pdf("Invoice 12"))
        clients.documents(asha).add(pdf("GST return"))
        val before = seenWith(asha.code)
        clients.newCode(asha)
        val now = clients.list().single()
        assertFalse(now.code == asha.code)
        assertEquals(before, seenWith(now.code))
        assertFalse(works(asha.code))
        assertEquals("no leftovers", 4, service.files.size)
    }

    /** Tries [work] with the connection lost after every possible number of requests, and then with it back. */
    private fun lostAnywhere(work: (Clients, Client) -> Unit, check: (before: Client, step: String) -> Unit) {
        listOf(false, true).forEach { arrives ->
            var requests = 0
            while (true) {
                service.files.clear()
                val client = clients.add("Asha")
                listOf("Invoice 12", "GST return").forEach { clients.documents(client).add(pdf(it)) }
                service.lastOneArrives = arrives
                service.left.set(requests)
                val finished = runCatching { work(clients, client) }.isSuccess
                val unused = service.left.get() > 0
                service.left.set(Int.MAX_VALUE)
                check(client, "after $requests requests, arrives: $arrives")
                if (finished && unused) break
                requests++
            }
            assertTrue("$requests", requests >= 3)
        }
    }

    @Test fun `losing the connection while changing the code never loses a document or leaves two codes`() = lostAnywhere(Clients::newCode) { before, step ->
        val now = clients.list().single()
        assertEquals(step, emptyList<String>(), now.old)
        assertEquals(step, setOf("Invoice 12", "GST return"), seenWith(now.code).keys)
        assertEquals(step, now.code == before.code, works(before.code))
        assertEquals("$step, no leftovers", 4, service.files.size)
    }

    @Test fun `losing the connection while deleting a client can always be put right`() = lostAnywhere(Clients::remove) { before, step ->
        clients.list().forEach(clients::remove)
        assertFalse(step, works(before.code))
        assertEquals("$step, no leftovers", setOf("clients.zip"), service.files.keys.toSet())
    }

    @Test fun `losing the connection while adding a client leaves nothing that cannot be found`() =
        lostAnywhere({ clients, _ -> clients.add("Ravi") }) { _, step ->
            clients.list().filter { it.name == "Ravi" }.forEach {
                clients.documents(it).add(pdf("Letter"))
                assertEquals(step, setOf("Letter"), seenWith(it.code).keys)
                clients.remove(it)
            }
            assertEquals("$step, no leftovers", 4, service.files.size)
        }

    @Test fun `the owner is told while an old code may still work`() {
        val asha = clients.add("Asha")
        clients.newCode(asha)
        service.broken = "DELETE"
        val waiting = clients.list().single()
        assertEquals(listOf(asha.code), waiting.old)
        assertTrue(works(asha.code))
        service.broken = null
        assertEquals(emptyList<String>(), clients.list().single().old)
        assertFalse(works(asha.code))
    }

    @Test fun `after a new key the list is brought over with the earlier one`() {
        val asha = clients.add("Asha")
        service.key = "dbk_new"
        assertThrows(KeyRefused::class.java) { clients.list() }
        owner.signIn("dbk_new")
        assertThrows(WrongSecret::class.java) { clients.list() }
        assertThrows("a list that cannot be read is never written over", WrongSecret::class.java) { clients.add("Ravi") }
        assertThrows(WrongSecret::class.java) { clients.bringOver("dbk_mistyped") }
        clients.bringOver("dbk_right")
        assertEquals(listOf(asha), clients.list())
        clients.startAgain()
        assertEquals(emptyList<Client>(), clients.list())
        assertTrue("codes given out still work", works(asha.code))
    }

    @Test fun `practice codes work on the same phone, and nothing leaves it`() {
        val phone = phone("practice")
        val practice = phone.practiseClients()
        val asha = practice.add("Asha")
        practice.documents(asha).add(pdf("Invoice 12"))
        val folder = phone.openWith(asha.code)
        assertEquals("bytes of Invoice 12", folder.download(folder.refresh().single()).readText())
        assertEquals(emptyList<String>(), service.asked.toList())
        assertNotNull(phone.client())
    }
}
