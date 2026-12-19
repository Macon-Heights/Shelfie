package me.alexandervortex.shelfie.data.local.file

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BookHashTest : FunSpec({
    test("identical imported bytes produce the same ID") {
        val bytes = "Shelfie".toByteArray()
        bytes.inputStream().sha256() shouldBe bytes.inputStream().sha256()
    }

    test("hash uses SHA-256 and has a stable known value") {
        "abc".byteInputStream().sha256() shouldBe
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
    }

    test("different bytes produce different IDs") {
        ("abc".byteInputStream().sha256() == "abd".byteInputStream().sha256()) shouldBe false
    }
})
