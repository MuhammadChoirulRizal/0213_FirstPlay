package com.firstplay.app

import com.firstplay.app.util.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun operationalMinutesHandlesMidnightCrossing() {
        val start = FormatUtils.toOperationalMinutes("23:00")!!
        val end = FormatUtils.toOperationalMinutes("01:30")!!
        assertEquals(1380, start)
        assertEquals(1530, end)
        assertEquals(150, end - start)
        assertEquals("01:30", FormatUtils.formatClock(end))
    }

    @Test
    fun generateSeatRowsMatchesCapacity() {
        val rows = FormatUtils.generateSeatRows(10)
        assertEquals(3, rows.size)
        assertEquals(listOf("A1", "A2", "A3", "A4"), rows[0].second)
        assertEquals(listOf("B1", "B2", "B3", "B4"), rows[1].second)
        assertEquals(listOf("C1", "C2"), rows[2].second)
    }

    @Test
    fun formatDurationDisplaysHoursAndMinutes() {
        assertEquals("2j 46m", FormatUtils.formatDuration(166))
        assertEquals("2 jam", FormatUtils.formatBookingDuration(120))
        assertEquals("1.5 jam", FormatUtils.formatBookingDuration(90))
    }

    @Test
    fun calculateEstimatedTotalIncludesSeatAndHourlyCost() {
        val total = FormatUtils.calculateEstimatedTotal(
            hargaPerKursi = 25000L,
            seatCount = 3,
            hargaPerJam = 75000L,
            durationMinutes = 120
        )
        assertEquals(225000L, total)
    }

    @Test
    fun normalizeBaseUrlEnsuresApiPrefixAndTrailingSlash() {
        assertEquals("http://10.0.2.2:3000/api/", FormatUtils.normalizeBaseUrl("10.0.2.2:3000"))
        assertEquals("http://192.168.1.5:3000/api/", FormatUtils.normalizeBaseUrl("http://192.168.1.5:3000/"))
        assertEquals("https://api.firstplay.id/api/", FormatUtils.normalizeBaseUrl("https://api.firstplay.id/api"))
        assertEquals("", FormatUtils.normalizeBaseUrl("   "))
    }

    @Test
    fun resolveImageModelHandlesBlankAndUrls() {
        assertNull(FormatUtils.resolveImageModel(""))
        assertEquals("https://example.com/poster.jpg", FormatUtils.resolveImageModel("https://example.com/poster.jpg"))
        assertTrue(FormatUtils.formatRupiah(75000).contains("75"))
    }
}
