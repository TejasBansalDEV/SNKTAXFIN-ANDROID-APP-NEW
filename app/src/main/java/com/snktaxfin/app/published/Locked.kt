package com.snktaxfin.app.published

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * A client's code, such as "K7QF-M2XP-9RTD". Always made by the app and never chosen by a person: the locked files are
 * in public, so the code is all that protects them. There are about 800,000 million million of these.
 */
object Code {
    /** No 0, O, 1, I or L, which look alike. */
    private const val LETTERS = "23456789ABCDEFGHJKMNPQRSTUVWXYZ"
    private const val LENGTH = 12
    private val random = SecureRandom()

    fun make() = String(CharArray(LENGTH) { LETTERS[random.nextInt(LETTERS.length)] })

    fun shown(code: String) = code.chunked(4).joinToString("-")

    /** The code in what was [typed], whatever the capitals, spaces and dashes. Null if it cannot be a code. */
    fun read(typed: String): String? = typed.uppercase().filter { it.isLetterOrDigit() }.takeIf { it.length == LENGTH && it.all(LETTERS::contains) }
}

/** Thrown when something was locked with a different secret, or has been changed since. */
class WrongSecret(cause: Throwable? = null) : IOException("Could not be unlocked", cause)

/** Locks and unlocks files. Everything is locked on this phone, so the storage service only ever holds locked files. */
class Secret(private val bytes: ByteArray) {
    val hex get() = bytes.toHex()

    fun derive(purpose: String): ByteArray = Mac.getInstance("HmacSHA256").run {
        init(SecretKeySpec(bytes, "HmacSHA256"))
        doFinal(purpose.toByteArray())
    }

    /** A new key every time, so locking the same file twice gives nothing away. */
    fun lock(name: String, from: InputStream, to: OutputStream) {
        val salt = ByteArray(SALT).also(SecureRandom()::nextBytes)
        to.write(salt)
        pieces(from, PIECE, Cipher.ENCRYPT_MODE, key(name, salt), to)
    }

    /** What has been written to [to] can be trusted only once this has returned. */
    fun unlock(name: String, from: InputStream, to: OutputStream) = try {
        pieces(from, PIECE + TAG, Cipher.DECRYPT_MODE, key(name, from.upTo(SALT)), to)
    } catch (e: GeneralSecurityException) {
        throw WrongSecret(e)
    }

    private fun key(name: String, salt: ByteArray) = SecretKeySpec(derive("file/$name/${salt.toHex()}"), "AES")

    /** In pieces, because Android holds all that it is given at once in memory. Each is numbered, and the last is marked, so none can be moved or cut off. */
    private fun pieces(from: InputStream, size: Int, mode: Int, key: SecretKeySpec, to: OutputStream) {
        var piece = from.upTo(size)
        var number = 0L
        while (true) {
            val next = if (piece.size < size) ByteArray(0) else from.upTo(size)
            val last = next.isEmpty()
            val place = ByteBuffer.allocate(12).putInt(if (last) 1 else 0).putLong(number++).array()
            to.write(Cipher.getInstance("AES/GCM/NoPadding").apply { init(mode, key, GCMParameterSpec(TAG * 8, place)) }.doFinal(piece))
            if (last) return
            piece = next
        }
    }

    companion object {
        private const val SALT = 32
        private const val PIECE = 64 * 1024
        private const val TAG = 16

        /** Slow on purpose, about a second on an old phone, so that trying many codes is hopeless. */
        fun ofCode(code: String) = Secret(
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(PBEKeySpec(code.toCharArray(), "snk-tax-fin/client".toByteArray(), 120_000, 256)).encoded,
        )

        /** The owner's key is long and random already. */
        fun ofKey(key: String) = Secret(Secret(key.toByteArray()).derive("snk-tax-fin/owner"))

        fun ofHex(hex: String) = Secret(hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray())
    }
}

private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }

/** The next [count] bytes, or fewer at the end. */
private fun InputStream.upTo(count: Int): ByteArray {
    val bytes = ByteArray(count)
    var have = 0
    while (have < count) {
        val read = read(bytes, have, count - have)
        if (read < 0) return bytes.copyOf(have)
        have += read
    }
    return bytes
}

/** Reads files that [LockedStorage] wrote. In public each has a name that says nothing about it, or the one name given. */
open class LockedSource(
    private val source: Source,
    protected val scratch: File,
    protected val secret: Secret,
    private val publicName: String? = null,
) : Source {
    protected fun hidden(name: String) = publicName ?: (secret.derive("name/$name").toHex().take(32) + ZIP)

    override fun read(name: String, to: OutputStream): Boolean = scratch.temporary { locked ->
        if (!locked.outputStream().use { source.read(hidden(name), it) }) return@temporary false
        ZipInputStream(locked.inputStream().buffered()).use { zip ->
            zip.nextEntry ?: throw WrongSecret()
            secret.unlock(name, zip, to)
        }
        true
    }
}

/** Locks every file before it reaches [storage]. The locked file goes inside a ZIP, because the storage service refuses unknown types. */
class LockedStorage(private val storage: Storage, scratch: File, secret: Secret, publicName: String? = null) :
    LockedSource(storage, scratch, secret, publicName), Storage {

    override fun write(name: String, type: String, content: File) = scratch.temporary { locked ->
        ZipOutputStream(locked.outputStream().buffered()).use { zip ->
            zip.setLevel(Deflater.NO_COMPRESSION)
            zip.putNextEntry(ZipEntry("locked"))
            content.inputStream().use { secret.lock(name, it, zip) }
        }
        if (locked.length() > LIMIT) throw TooLarge()
        storage.write(hidden(name), "application/zip", locked)
    }

    override fun delete(name: String) = storage.delete(hidden(name))
}

/** Lends a file in this folder to [use], and deletes it afterwards. */
fun <T> File.temporary(use: (File) -> T): T {
    mkdirs()
    val file = File.createTempFile("work", null, this)
    try {
        return use(file)
    } finally {
        file.delete()
    }
}

@Throws(IOException::class)
fun Storage.writeText(name: String, text: String, scratch: File) = scratch.temporary {
    it.writeText(text)
    write(name, "application/json", it)
}
