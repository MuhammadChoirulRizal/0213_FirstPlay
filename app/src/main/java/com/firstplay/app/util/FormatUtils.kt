package com.firstplay.app.util

import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.ceil

object FormatUtils {
    private val idLocale = Locale("id", "ID")
    private val rupiahFormat = NumberFormat.getNumberInstance(idLocale)

    fun formatRupiah(amount: Long): String {
        return "Rp ${rupiahFormat.format(amount)}"
    }

    fun formatDuration(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}j ${m}m"
            h > 0 -> "$h jam"
            else -> "${m}m"
        }
    }

    fun formatBookingDuration(minutes: Int): String {
        val hours = minutes / 60.0
        return if (minutes % 60 == 0) {
            "${minutes / 60} jam"
        } else {
            "${"%.1f".format(Locale.US, hours)} jam"
        }
    }

    fun metaString(meta: Map<String, Any?>?, key: String, default: String = ""): String {
        val value = meta?.get(key) ?: return default
        return when (value) {
            is Number -> {
                val d = value.toDouble()
                if (d % 1.0 == 0.0) d.toLong().toString() else d.toString()
            }
            is List<*> -> value.joinToString(", ")
            else -> value.toString()
        }
    }

    fun metaLong(meta: Map<String, Any?>?, key: String, default: Long = 0L): Long {
        val value = meta?.get(key) ?: return default
        return when (value) {
            is Number -> value.toLong()
            is String -> value.toLongOrNull() ?: default
            else -> default
        }
    }

    fun metaStringList(meta: Map<String, Any?>?, key: String): List<String> {
        val value = meta?.get(key) ?: return emptyList()
        return when (value) {
            is List<*> -> value.mapNotNull { it?.toString()?.trim() }.filter { it.isNotEmpty() }
            is String -> value.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            else -> emptyList()
        }
    }

    data class DateChip(
        val apiDate: String,
        val dayName: String,
        val dayMonth: String
    )

    fun buildUpcomingDates(days: Int = 7): List<DateChip> {
        val apiFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("EEE", idLocale)
        val dmFmt = SimpleDateFormat("dd MMM", idLocale)
        val cal = Calendar.getInstance()
        return List(days) { idx ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, idx) }
            val d = c.time
            val rawDay = dayFmt.format(d).take(3)
            DateChip(
                apiDate = apiFmt.format(d),
                dayName = rawDay,
                dayMonth = dmFmt.format(d)
            )
        }
    }

    fun formatDisplayDate(apiDate: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(apiDate.take(10)) ?: return apiDate
            val out = SimpleDateFormat("EEE, dd MMM yyyy", idLocale)
            out.format(date)
        } catch (_: Exception) {
            apiDate
        }
    }

    fun toOperationalMinutes(timeStr: String): Int? {
        val parts = timeStr.trim().take(5).split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        var total = h * 60 + m
        if (h in 0..5) total += 24 * 60
        return total
    }

    fun formatClock(opMinutes: Int): String {
        val norm = ((opMinutes % 1440) + 1440) % 1440
        val h = norm / 60
        val m = norm % 60
        return "%02d:%02d".format(Locale.US, h, m)
    }

    fun calculateEstimatedTotal(
        hargaPerKursi: Long,
        seatCount: Int,
        hargaPerJam: Long,
        durationMinutes: Int
    ): Long {
        if (seatCount <= 0 || durationMinutes <= 0) return 0L
        val seatCost = hargaPerKursi.coerceAtLeast(0L) * seatCount
        val roomCost = kotlin.math.round((hargaPerJam.coerceAtLeast(0L) * durationMinutes) / 60.0).toLong()
        return seatCost + roomCost
    }

    fun resolveImageModel(pathOrUrl: String?): Any? {
        val trimmed = pathOrUrl?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("content://")) {
            return trimmed
        }
        val cleanPath = trimmed.removePrefix("file://")
        val file = File(cleanPath)
        return if (file.exists()) file else trimmed
    }

    fun normalizeBaseUrl(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return ""
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "http://$trimmed"
        }
        val withoutTrailing = withScheme.trimEnd('/')
        return if (withoutTrailing.endsWith("/api")) {
            "$withoutTrailing/"
        } else {
            "$withoutTrailing/api/"
        }
    }

    /**
     * Menghasilkan denah kursi terstruktur (A1..A4, B1..B4, dst) sesuai kapasitas ruangan.
     */
    fun generateSeatRows(kapasitas: Int): List<Pair<String, List<String>>> {
        val cap = kapasitas.coerceAtLeast(1)
        val cols = when {
            cap <= 4 -> cap
            else -> 4
        }
        val rowCount = ceil(cap.toDouble() / cols).toInt()
        val rows = mutableListOf<Pair<String, List<String>>>()
        var created = 0
        for (r in 0 until rowCount) {
            val rowLetter = ('A' + r).toString()
            val rowSeats = mutableListOf<String>()
            for (c in 1..cols) {
                if (created < cap) {
                    rowSeats.add("$rowLetter$c")
                    created++
                }
            }
            if (rowSeats.isNotEmpty()) rows.add(rowLetter to rowSeats)
        }
        return rows
    }
}
