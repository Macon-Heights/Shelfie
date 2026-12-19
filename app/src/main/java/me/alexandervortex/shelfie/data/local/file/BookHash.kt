package me.alexandervortex.shelfie.data.local.file

import java.io.InputStream
import java.security.MessageDigest

/** SHA-256 of the exact imported bytes, independent of the file name. */
internal fun InputStream.sha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    while (true) {
        val count = read(buffer)
        if (count == -1) break
        digest.update(buffer, 0, count)
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}
