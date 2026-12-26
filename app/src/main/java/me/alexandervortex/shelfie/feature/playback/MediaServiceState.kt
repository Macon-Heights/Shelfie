package me.alexandervortex.shelfie.feature.playback

import me.alexandervortex.shelfie.feature.settings.model.SpeechRateValue
import me.alexandervortex.shelfie.feature.settings.model.TimerValue

data class MediaServiceState(
    val isPlaying: Boolean = false,
    val error: String = "",

    val speed: SpeechRateValue = SpeechRateValue.DEFAULT,
    val timer: TimerValue = TimerValue.OFF,
    val timerDeadlineElapsedRealtime: Long? = null,

    val position: SpeechPosition = SpeechPosition(),

    val title: String? = null,
    val author: String? = null,
)
/** TTS state: a part index is not a scroll offset in pixels. */
data class SpeechPosition(
    val index: Int = 0,
    val partIndex: Int = 0,
)
