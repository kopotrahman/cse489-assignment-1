package com.example.assignment_01

/** The app's arithmetic, kept free of Android classes so it can be unit tested. */
object ChangeCalculator {

    /** Available Taka notes, largest first. */
    val NOTES = listOf(500, 100, 50, 20, 10, 5, 2, 1)

    /** Keeps the amount inside an Int and the note counts inside their column. */
    const val MAX_DIGITS = 8

    /** Adds [digit] to the right of [amount]; an empty string means nothing was entered. */
    fun appendDigit(amount: String, digit: Int): String {
        require(digit in 0..9)
        return when {
            amount == "0" -> digit.toString()
            amount.length >= MAX_DIGITS -> amount
            else -> amount + digit
        }
    }

    /** Returns how many of each note make up [amount], using as few notes as possible. */
    fun changeFor(amount: Int): Map<Int, Int> {
        var remaining = amount
        return NOTES.associateWith { note ->
            val count = remaining / note
            remaining %= note
            count
        }
    }
}
