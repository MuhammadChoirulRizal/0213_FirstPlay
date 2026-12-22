package com.firstplay.app

import com.firstplay.app.data.model.Category
import com.firstplay.app.ui.viewmodel.BookingDraft
import org.junit.Assert.assertEquals
import org.junit.Test

class BookingDraftTest {

    @Test
    fun bookingDraftCalculatesMidnightCrossingDurationAndPrice() {
        val category = Category(
            idCategory = "cat-1",
            nama = "VIP 1 - 8",
            kapasitas = 6,
            hargaPerKursi = 25000L,
            metadata = mapOf("harga_per_jam" to 75000L)
        )
        val draft = BookingDraft(
            selectedCategory = category,
            startSlot = "23:00",
            endSlot = "01:00",
            selectedSeats = listOf("A1", "A2")
        )

        assertEquals(120, draft.durationMinutes)
        assertEquals(200000L, draft.estimatedTotal)
    }

    @Test
    fun bookingDraftReturnsZeroWhenIncomplete() {
        val draft = BookingDraft(startSlot = "14:00", endSlot = null)
        assertEquals(0, draft.durationMinutes)
        assertEquals(0L, draft.estimatedTotal)
    }
}
