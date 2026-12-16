package io.github.davshn.narsil

// Light by day and dark by night, at the same hours as the page's lib/mode.js.
object Daylight {
    fun isDay(hour: Int): Boolean = hour in 6..17
}
