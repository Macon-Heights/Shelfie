package me.alexandervortex.shelfie.feature.settings.model

enum class TimerValue(
    val value: Int,
) : Switchable<TimerValue> {

    OFF(0),
    TEST(1),
    MIN_20(20),
    MIN_40(40),
    HOUR(60);
}

interface Switchable<T : Enum<T>>

inline fun <reified T> T.next(): T where T : Enum<T>, T : Switchable<T> {
    val values = enumValues<T>()
    val nextIndex = (ordinal + 1) % values.size
    return values[nextIndex]
}

inline fun <reified T> T.prev(): T where T : Enum<T>, T : Switchable<T> {
    val values = enumValues<T>()
    val prevIndex = if (ordinal - 1 < 0) values.lastIndex else ordinal - 1
    return values[prevIndex]
}