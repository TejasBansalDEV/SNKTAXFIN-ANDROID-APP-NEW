package com.snktaxfin.app.published

import java.io.IOException
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * A document that the owner has published. [file] is its name in storage: a random ID and an ending, such as
 * "….pdf". Pictures and PDFs are stored as they are. Every other type is stored inside a ZIP, "….xlsx.zip", because
 * the storage service refuses many types.
 */
data class PublishedFile(val file: String, val title: String, val size: Long) {
    val ending: String = file.split('.')[1]
    val isPdf = ending == "pdf"

    /** Whether the app can show it by itself. Anything else opens in another app on the phone. */
    val opensHere = !file.endsWith(ZIP)

    /** "PDF" or "DOCX". */
    val kind = ending.uppercase()
}

const val ZIP = ".zip"

/** The list of what is published, kept beside the files. */
const val INDEX = "documents.json"

private val SAFE_NAME = Regex("""[0-9a-f-]{36}\.[a-z0-9]{1,8}(\.zip)?""")

/** Leaves out any entry whose file name could point somewhere else. */
fun readIndex(text: String): List<PublishedFile> = try {
    val documents = JSONObject(text).getJSONArray("documents")
    List(documents.length()) { documents.getJSONObject(it) }
        .filter { SAFE_NAME.matches(it.getString("file")) }
        .map { PublishedFile(it.getString("file"), it.getString("title"), it.optLong("size")) }
} catch (e: JSONException) {
    throw IOException(e)
}

fun writeIndex(files: List<PublishedFile>): String {
    val documents = JSONArray()
    files.forEach { documents.put(JSONObject().put("file", it.file).put("title", it.title).put("size", it.size)) }
    return JSONObject().put("documents", documents).toString()
}
