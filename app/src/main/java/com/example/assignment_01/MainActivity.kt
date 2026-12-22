package com.example.assignment_01

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

class MainActivity : AppCompatActivity() {

    /** Digits entered so far; empty when nothing has been entered. */
    private var amount = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        // Android picks the phone/tablet and portrait/landscape version of this layout.
        setContentView(R.layout.activity_main)
        setSupportActionBar(findViewById(R.id.toolbar))
        keepClearOfSystemBars()

        amount = savedInstanceState?.getString(KEY_AMOUNT).orEmpty()

        DIGIT_KEYS.forEachIndexed { digit, id ->
            findViewById<View>(id).setOnClickListener {
                amount = ChangeCalculator.appendDigit(amount, digit)
                showAmount()
            }
        }
        findViewById<View>(R.id.key_clear).setOnClickListener {
            amount = ""
            showAmount()
        }
        showAmount()
    }

    /** Rotating destroys the activity, so the amount is saved here and read in onCreate. */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_AMOUNT, amount)
    }

    private fun showAmount() {
        findViewById<TextView>(R.id.amount).text =
            if (amount.isEmpty()) getString(R.string.taka_label)
            else getString(R.string.taka_amount, amount)

        val change = ChangeCalculator.changeFor(amount.toIntOrNull() ?: 0)
        COUNT_VIEWS.forEach { (note, id) ->
            findViewById<TextView>(id).text = change.getValue(note).toString()
        }
    }

    private fun keepClearOfSystemBars() {
        val appBar = findViewById<View>(R.id.app_bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { main, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            appBar.updatePadding(top = bars.top)
            main.updatePadding(left = bars.left, right = bars.right, bottom = bars.bottom)
            insets
        }
    }

    private companion object {
        const val KEY_AMOUNT = "amount"

        /** The index of each key is its digit. */
        val DIGIT_KEYS = listOf(
            R.id.key_0, R.id.key_1, R.id.key_2, R.id.key_3, R.id.key_4,
            R.id.key_5, R.id.key_6, R.id.key_7, R.id.key_8, R.id.key_9
        )

        val COUNT_VIEWS = mapOf(
            500 to R.id.count_500, 100 to R.id.count_100, 50 to R.id.count_50, 20 to R.id.count_20,
            10 to R.id.count_10, 5 to R.id.count_5, 2 to R.id.count_2, 1 to R.id.count_1
        )
    }
}
