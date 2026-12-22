VangtiChai - CSE 489 Assignment 1
=================================

Enter an amount in Taka on the keypad and the app shows the change in notes of
500, 100, 50, 20, 10, 5, 2 and 1. CLEAR resets the amount.

Language: Kotlin, with XML layouts (ConstraintLayout)
Minimum:  API 21 (Android 5.0)

How it works
------------
- Each digit is added to the right of the amount (2, 23, 234). At most 8 digits.
- The amount is saved in onSaveInstanceState, so it and the change list survive
  rotation.
- Android picks one of four layouts:
    res/layout                phone, portrait
    res/layout-land           phone, landscape
    res/layout-sw600dp        tablet, portrait
    res/layout-sw600dp-land   tablet, landscape
- Text sizes, margins and padding are in res/values/sizes.xml, with larger tablet
  values in res/values-sw600dp/sizes.xml.

Devices and screens tested
--------------------------
Real device:
- Sony SO-54C, 1080x2520, Android 14 (portrait)

Simulated screens, portrait and landscape, using Robolectric (not the emulator):
- Pixel XL size      411 x 731 dp
- Nexus 10 size      800 x 1280 dp
- Small phone        320 x 533 dp
- Tall phone         412 x 915 dp
- 7 inch tablet      600 x 960 dp

These tests type an amount, rotate, clear, and check that nothing overlaps or is
cut off. Run them with:  gradlew testDebugUnitTest
Pictures of each screen are saved in app/build/screenshots.
