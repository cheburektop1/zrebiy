package com.example.zhrebiy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicTest {
    @Test fun blankFieldsAreRejected() {
        val errors = validate("  ", listOf("a", " "))
        assertTrue(errors.emptyName)
        assertEquals(setOf(1), errors.emptyOptions)
        assertFalse(errors.isValid)
    }

    @Test fun emptySetCanBeSaved() {
        assertTrue(validate("Игры", emptyList()).isValid)
    }

    @Test fun russianPlurals() {
        assertEquals("1 вариант", plural(1))
        assertEquals("3 варианта", plural(3))
        assertEquals("5 вариантов", plural(5))
        assertEquals("11 вариантов", plural(11))
        assertEquals("21 вариант", plural(21))
    }
}
