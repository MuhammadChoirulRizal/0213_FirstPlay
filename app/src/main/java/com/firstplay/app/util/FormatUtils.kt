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
