package com.example.assignment_01

import org.junit.Assert.assertEquals
import org.junit.Test

class ChangeCalculatorTest {

    private fun counts(amount: Int) = ChangeCalculator.changeFor(amount).values.toList()

    @Test
    fun matchesTheAssignmentScreenshots() {
        //                  500 100 50 20 10  5  2  1
        assertEquals(listOf(0, 0, 0, 0, 0, 0, 0, 0), counts(0))
        assertEquals(listOf(0, 0, 0, 0, 0, 1, 0, 1), counts(6))
        assertEquals(listOf(0, 0, 1, 0, 1, 1, 1, 1), counts(68))
        assertEquals(listOf(1, 1, 1, 1, 1, 1, 1, 1), counts(688))
        assertEquals(listOf(13, 3, 1, 1, 1, 0, 0, 0), counts(6880))
    }

    @Test
    fun notesAlwaysAddUpToTheAmount() {
        for (amount in 0..5000) {
            assertEquals(amount, ChangeCalculator.changeFor(amount).entries.sumOf { it.key * it.value })
        }
    }

    @Test
    fun digitsAreAddedFromTheRight() {
        val typed = listOf(2, 3, 4).runningFold("", ChangeCalculator::appendDigit)
        assertEquals(listOf("", "2", "23", "234"), typed)
    }

    @Test
    fun leadingZeroIsReplaced() {
        assertEquals("0", ChangeCalculator.appendDigit("0", 0))
        assertEquals("7", ChangeCalculator.appendDigit("0", 7))
    }

    @Test
    fun extraDigitsAreIgnoredAtTheLimit() {
        assertEquals("99999999", ChangeCalculator.appendDigit("99999999", 1))
    }
}
