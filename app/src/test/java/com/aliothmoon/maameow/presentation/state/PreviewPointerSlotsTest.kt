package com.aliothmoon.maameow.presentation.state

import com.aliothmoon.maameow.maa.TouchPointerSequence
import org.junit.Assert.assertEquals
import org.junit.Test

class PreviewPointerSlotsTest {

    private val slots = PreviewPointerSlots()

    @Test
    fun startsAtHighestContact() {
        assertEquals(15, slots.acquire(100L))
        assertEquals(14, slots.acquire(101L))
        assertEquals(15, slots.indexOf(100L))
        assertEquals(14, slots.indexOf(101L))
    }

    @Test
    fun acquireIsIdempotentForSamePointer() {
        assertEquals(15, slots.acquire(100L))
        assertEquals(15, slots.acquire(100L))
        assertEquals(14, slots.acquire(101L))
    }

    @Test
    fun releasedSlotIsReusedByNextPointer() {
        slots.acquire(100L)
        slots.acquire(101L)
        assertEquals(15, slots.release(100L))
        assertEquals(-1, slots.indexOf(100L))
        assertEquals(15, slots.acquire(102L))
        assertEquals(14, slots.indexOf(101L))
    }

    @Test
    fun releaseUnknownPointerReturnsMinusOne() {
        assertEquals(-1, slots.release(999L))
    }

    @Test
    fun releasingHeldContactsUsesLastPositionAndSkipsReleasedContacts() {
        val first = slots.acquire(100L)
        val second = slots.acquire(101L)
        slots.rememberPosition(first, 10, 20)
        slots.rememberPosition(first, 30, 40)
        slots.rememberPosition(second, 50, 60)
        slots.release(101L)

        val released = mutableListOf<Triple<Int, Int, Int>>()
        slots.releaseHeld { contact, x, y -> released.add(Triple(contact, x, y)) }
        slots.releaseHeld { contact, x, y -> released.add(Triple(contact, x, y)) }

        assertEquals(listOf(Triple(first, 30, 40)), released)
        assertEquals(-1, slots.indexOf(100L))
    }

    @Test
    fun fullTableRejectsNewPointer() {
        val max = TouchPointerSequence.MAX_CONTACTS
        for (i in 0 until max) {
            assertEquals(max - 1 - i, slots.acquire(1000L + i))
        }
        assertEquals(-1, slots.acquire(2000L))
        slots.release(1000L)
        assertEquals(max - 1, slots.acquire(2000L))
    }
}
