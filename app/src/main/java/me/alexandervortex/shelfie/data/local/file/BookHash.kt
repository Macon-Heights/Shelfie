package me.alexandervortex.shelfie.data.local.file

import java.io.InputStream
import java.io.OutputStream
import java.security.DigestInputStream
import java.security.MessageDigest

/** Copy a book once while computing its content identity (SHA-256). */
internal fun InputStream.copyAndHash(output: OutputStream): String {
    val digest = MessageDigest.getInstance("SHA-256")
    DigestInputStream(this, digest).copyTo(output)
    return digest.digest().joinToString("") { "%02x".format(it) }
}
