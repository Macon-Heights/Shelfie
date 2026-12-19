package me.alexandervortex.shelfie.data.local.file

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.io.ByteArrayOutputStream

class BookHashTest : FunSpec({

    test("same file bytes always have the same SHA-256 identity") {
        val bytes = "abc".toByteArray()
        val first = bytes.inputStream().copyAndHash(ByteArrayOutputStream())
        val second = bytes.inputStream().copyAndHash(ByteArrayOutputStream())
        first shouldBe second
        first shouldBe "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
    }

    test("hashing copies all bytes unchanged") {
        val source = ByteArray(20_000) { it.toByte() }
        val output = ByteArrayOutputStream()
        val id = source.inputStream().copyAndHash(output)
        output.toByteArray().contentEquals(source) shouldBe true
        id.length shouldBe 64
    }

    test("one byte changes the identity") {
        val first = "abc".byteInputStream().copyAndHash(ByteArrayOutputStream())
        val second = "abd".byteInputStream().copyAndHash(ByteArrayOutputStream())
        (first == second) shouldBe false
    }
})
