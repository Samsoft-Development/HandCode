package am.samsoft.handcode.ui.sandbox

import java.util.TimeZone

/**
 * Как давно изменили программу — для подписи в списке: «только что», «5 мин назад»,
 * «сегодня, 16:43», «вчера, 09:10» или дата. Чистая логика без Android: её проверяют тесты.
 */
sealed interface ChangedTime {
    data object JustNow : ChangedTime
    data class MinutesAgo(val minutes: Int) : ChangedTime
    data class Today(val time: Long) : ChangedTime
    data class Yesterday(val time: Long) : ChangedTime
    data class Earlier(val time: Long) : ChangedTime

    companion object {
        private const val MINUTE = 60_000L
        private const val HOUR = 60 * MINUTE
        private const val DAY = 24 * HOUR

        fun of(time: Long, now: Long, timeZone: TimeZone = TimeZone.getDefault()): ChangedTime {
            val passed = now - time
            // Время из будущего бывает, если на телефоне переводили часы: считаем, что «только что».
            if (passed < MINUTE) return JustNow
            if (passed < HOUR) return MinutesAgo((passed / MINUTE).toInt())
            return when (day(now, timeZone) - day(time, timeZone)) {
                0L -> Today(time)
                1L -> Yesterday(time)
                else -> Earlier(time)
            }
        }

        /** Номер календарного дня с учётом часового пояса. */
        private fun day(time: Long, timeZone: TimeZone): Long =
            Math.floorDiv(time + timeZone.getOffset(time), DAY)
    }
}
