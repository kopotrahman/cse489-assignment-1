package com.example.assignment_01

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Runs the real screen at several sizes. Pictures are saved in app/build/screenshots. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class MainActivityTest(private val device: String, private val size: String) {

    @Test
    fun typingRotatingAndClearing() {
        RuntimeEnvironment.setQualifiers(size)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity {
                it.check("Taka:", 0, 0, 0, 0, 0, 0, 0, 0)
                it.type("6880")
                it.check("Taka: 6880", 13, 3, 1, 1, 1, 0, 0, 0)
                it.save("before")
            }

            RuntimeEnvironment.setQualifiers("+land")
            scenario.recreate()
            scenario.onActivity {
                it.check("Taka: 6880", 13, 3, 1, 1, 1, 0, 0, 0)
                it.save("rotated")
                it.findViewById<View>(R.id.key_clear).performClick()
                it.check("Taka:", 0, 0, 0, 0, 0, 0, 0, 0)
                it.type("99999999")
                it.check("Taka: 99999999", 199999, 4, 1, 2, 0, 1, 2, 0)
            }
        }
    }

    private fun MainActivity.type(digits: String) = digits.forEach { digit ->
        val root = findViewById<ViewGroup>(R.id.main)
        (0 until root.childCount).map(root::getChildAt)
            .first { it.isClickable && (it as TextView).text.toString() == digit.toString() }
            .performClick()
    }

    private fun MainActivity.check(amount: String, vararg counts: Int) {
        assertEquals(amount, findViewById<TextView>(R.id.amount).text.toString())
        val ids = listOf(
            R.id.count_500, R.id.count_100, R.id.count_50, R.id.count_20,
            R.id.count_10, R.id.count_5, R.id.count_2, R.id.count_1
        )
        assertEquals(counts.map(Int::toString), ids.map { findViewById<TextView>(it).text.toString() })
        checkNothingOverlapsOrIsCutOff()
    }

    private fun MainActivity.checkNothingOverlapsOrIsCutOff() {
        val root = findViewById<ViewGroup>(R.id.main)
        root.measure(
            View.MeasureSpec.makeMeasureSpec(root.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(root.height, View.MeasureSpec.EXACTLY)
        )
        root.layout(root.left, root.top, root.right, root.bottom)
        val views = (0 until root.childCount).map(root::getChildAt).filter { it.width > 0 && it.visibility == View.VISIBLE }
        assertEquals("app bar, amount, 16 note texts, 11 keys", 29, views.size)
        val boxes = views.map { it to Rect(it.left, it.top, it.right, it.bottom) }
        fun name(view: View) = resources.getResourceEntryName(view.id)
        boxes.forEachIndexed { i, (a, boxA) ->
            assertTrue("$device: ${name(a)} is off screen $boxA", Rect(0, 0, root.width, root.height).contains(boxA))
            boxes.drop(i + 1).forEach { (b, boxB) ->
                assertTrue("$device: ${name(a)} overlaps ${name(b)}", !Rect.intersects(boxA, boxB))
            }
        }
    }

    private fun MainActivity.save(step: String) {
        val view = window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val folder = File("build/screenshots").apply { mkdirs() }
        File(folder, "${device}_$step.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    companion object {
        @JvmStatic
        @Parameters(name = "{0}")
        fun devices() = listOf(
            arrayOf("pixel_xl", "w411dp-h731dp-port-xhdpi"),
            arrayOf("nexus_10", "w800dp-h1280dp-port-xhdpi"),
            arrayOf("small_phone", "w320dp-h533dp-port-xhdpi"),
            arrayOf("tall_phone", "w412dp-h915dp-port-xhdpi"),
            arrayOf("tablet_7in", "w600dp-h960dp-port-xhdpi")
        )
    }
}
