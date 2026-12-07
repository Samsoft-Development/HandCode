package am.samsoft.handcode.ui.sandbox

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone

class ChangedTimeTest {

    private val utc = TimeZone.getTimeZone("UTC")
    private val minute = 60_000L
    private val hour = 60 * minute

    // 7 декабря 2026, 16:43 UTC.
    private val now = 1_796_661_780_000L

    private fun of(time: Long, zone: TimeZone = utc) = ChangedTime.of(time, now, zone)

    @Test
    fun justNow() {
        assertEquals(ChangedTime.JustNow, of(now - 30_000))
        assertEquals(ChangedTime.JustNow, of(now + hour))
    }

    @Test
    fun minutesAgo() {
        assertEquals(ChangedTime.MinutesAgo(1), of(now - minute))
        assertEquals(ChangedTime.MinutesAgo(59), of(now - 59 * minute - 59_000))
    }

    @Test
    fun todayYesterdayEarlier() {
        assertEquals(ChangedTime.Today(now - 16 * hour), of(now - 16 * hour))
        assertEquals(ChangedTime.Yesterday(now - 17 * hour), of(now - 17 * hour))
        assertEquals(ChangedTime.Earlier(now - 41 * hour), of(now - 41 * hour))
    }

    @Test
    fun timeZoneMovesDayBorder() {
        // В Ереване (UTC+4) сейчас 20:43, а 20 часов назад было 00:43 того же дня.
        val yerevan = TimeZone.getTimeZone("Asia/Yerevan")
        assertEquals(ChangedTime.Today(now - 20 * hour), of(now - 20 * hour, yerevan))
        assertEquals(ChangedTime.Yesterday(now - 20 * hour), of(now - 20 * hour, utc))
    }
}
