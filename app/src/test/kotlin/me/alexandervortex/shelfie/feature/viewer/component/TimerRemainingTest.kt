package me.alexandervortex.shelfie.feature.viewer.component

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class TimerRemainingTest : FunSpec({
    test("formats countdown at hour, minute and second boundaries") {
        formatTimerRemaining(3_600_000L) shouldBe "1:00m"
        formatTimerRemaining(3_599_000L) shouldBe "59:59s"
        formatTimerRemaining(103_000L) shouldBe "1:43s"
        formatTimerRemaining(59_000L) shouldBe "59s"
    }

    test("rounds up partial seconds and clamps expired timers") {
        formatTimerRemaining(1L) shouldBe "1s"
        formatTimerRemaining(0L) shouldBe "0s"
        formatTimerRemaining(-1L) shouldBe "0s"
    }
})
