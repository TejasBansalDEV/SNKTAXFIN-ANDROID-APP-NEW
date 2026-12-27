package com.snktaxfin.app.published

import java.io.File
import java.io.IOException
import java.util.zip.ZipInputStream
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
class OwnerDocumentsTest {
    @get:Rule val temporary = TemporaryFolder()
    private val service = FakeDbbyte()
    private val documents by lazy { Documents(File(temporary.root, "app"), service.address, service.server) }
    private val client get() = documents.published
    private val store by lazy { File(temporary.root, "app/published") }

    @After fun stop() = service.close()

    private fun pdf(title: String, text: String = "bytes of $title") =
        ReadyFile(temporary.newFile().apply { writeText(text) }, title, "pdf", "application/pdf")

    private fun titles() = client.refresh().map { it.title }

    @Test fun `only the right key signs in, and it is remembered until signing out`() {
        assertThrows(KeyRefused::class.java) { documents.signIn("dbk_wrong") }
        assertNull(documents.owner())
        documents.signIn("dbk_right")
        assertNotNull(documents.owner())
        documents.signOut()
        assertNull(documents.owner())
    }

    @Test fun `without internet nobody is signed in and the key is not blamed`() {
        service.up = false
        val failure = assertThrows(IOException::class.java) { documents.signIn("dbk_right") }
        assertFalse(failure is KeyRefused)
        assertNull(documents.owner())
    }

    @Test fun `clients see what the owner adds, renames, replaces and deletes`() {
        val owner = documents.signIn("dbk_right")
        owner.add(pdf("Bar Council"))
        owner.add(pdf("LL.B"))
        assertEquals(listOf("Bar Council", "LL.B"), titles())

        owner.rename(owner.list().first(), "Bar Council \"enrolment\", 2001")
        assertEquals(listOf("Bar Council \"enrolment\", 2001", "LL.B"), titles())

        val old = client.refresh().first()
        val oldCopy = client.download(old)
        owner.replace(old, pdf("ignored", "newer"))
        val new = client.refresh().first()
        assertEquals(old.title, new.title)
        assertEquals("newer", client.download(new).readText())
        assertFalse(oldCopy.exists())

        owner.remove(new)
        assertEquals(listOf("LL.B"), titles())
        assertEquals("only the list and one file are left", 2, service.files.size)
    }

    @Test fun `every change asks for the old list to be dropped, and asks again if that fails`() {
        val owner = documents.signIn("dbk_right")
        owner.add(pdf("LL.B"))
        assertEquals("one for the file and one for the list", 2, service.asked.count { it == "POST /purge" })
        service.broken = "POST /purge"
        owner.add(pdf("MA"))
        assertEquals(2 + 6, service.asked.count { it == "POST /purge" })
        assertEquals("the change is kept", listOf("LL.B", "MA"), titles())
    }

    @Test fun `a failed change leaves the published list as it was`() {
        val owner = documents.signIn("dbk_right")
        owner.add(pdf("LL.B"))
        val before = service.files.keys.toSet()
        // The file arrives, but the list cannot be read, so it must not be written either.
        service.broken = "GET /storage/snktaxfin-documents/download"
        assertThrows(IOException::class.java) { owner.add(pdf("MA")) }
        assertEquals(before, service.files.keys.toSet())
        service.broken = null
        assertEquals(listOf("LL.B"), titles())
    }

    @Test fun `a cancelled key can change nothing`() {
        val owner = documents.signIn("dbk_right")
        owner.add(pdf("LL.B"))
        service.key = "dbk_new"
        assertThrows(KeyRefused::class.java) { owner.add(pdf("MA")) }
        assertThrows(KeyRefused::class.java) { owner.remove(client.refresh().first()) }
        assertEquals("clients are not affected", listOf("LL.B"), titles())
    }

    @Test fun `practice never leaves the phone`() {
        val practice = documents.practise()
        practice.add(pdf("LL.B"))
        practice.rename(practice.list().single(), "Degree")
        assertEquals(listOf("Degree"), documents.practise().list().map { it.title })
        practice.remove(practice.list().single())
        assertEquals(0, practice.list().size)
        assertEquals(emptyList<String>(), service.asked.toList())
    }

    @Test fun `a file is downloaded once and works offline after that`() {
        assertNull(client.saved())
        documents.signIn("dbk_right").add(pdf("LL.B"))
        val file = client.refresh().single()
        client.download(file)
        service.up = false
        assertThrows(IOException::class.java) { client.refresh() }
        assertEquals(listOf(file), client.saved())
        assertEquals("bytes of LL.B", client.download(file).readText())
        assertEquals(1, service.asked.count { it == "GET /public/${file.file}" })
    }

    @Test fun `a failed download leaves nothing behind`() {
        documents.signIn("dbk_right").add(pdf("LL.B"))
        val file = client.refresh().single()
        service.up = false
        assertThrows(IOException::class.java) { client.download(file) }
        assertEquals(listOf(INDEX), store.list()!!.toList())
    }

    @Test fun `a list that points outside the app's own folder is not followed`() {
        val good = "123e4567-e89b-12d3-a456-426614174000.pdf"
        val names = listOf("../../escape.pdf", "/etc/hosts", "a.pdf", "$good/../../x", good)
        service.files[INDEX] = names.joinToString(",", """{"documents":[""", "]}") { """{"file":"$it","title":"x","size":1}""" }.toByteArray()
        assertEquals(listOf(good), client.refresh().map { it.file })
    }

    @Test fun `other types come back whole, with a safe name`() {
        val bytes = ByteArray(300_000) { (it * 7).toByte() }
        val zip = temporary.newFile().apply {
            java.util.zip.ZipOutputStream(outputStream()).use {
                it.putNextEntry(java.util.zip.ZipEntry("../../evil.xlsx"))
                it.write(bytes)
            }
        }
        documents.signIn("dbk_right").add(ReadyFile(zip, "Rates 2026/27: final", "xlsx$ZIP", "application/zip"))
        val file = client.refresh().single()
        assertEquals("XLSX", file.kind)
        assertFalse(file.opensHere)
        val copy = client.forOtherApp(file)
        assertEquals(File(store, "open/Rates 2026_27_ final.xlsx"), copy)
        assertArrayEquals(bytes, copy.readBytes())
        assertTrue(ZipInputStream(service.files[file.file]!!.inputStream()).use { it.nextEntry != null })
    }
}
