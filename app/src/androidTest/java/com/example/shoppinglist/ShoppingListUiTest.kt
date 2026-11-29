package com.example.shoppinglist

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.os.SystemClock
import android.view.View
import android.widget.TextView
import androidx.core.content.IntentCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matcher
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.not
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShoppingListUiTest {
    @Test
    fun addsAProductAndSharesItsNameAndQuantity() {
        val name = "Мляко"
        val chooser = hasAction(Intent.ACTION_CHOOSER)
        Intents.init()
        try {
            Intents.intending(chooser).respondWith(Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null))
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                var title = ""
                scenario.onActivity { title = it.getString(R.string.app_name) }

                onView(withId(R.id.share_list_button)).check(matches(not(isEnabled())))
                onView(withId(R.id.add_product_button)).perform(click())
                onView(withId(R.id.product_name_input)).perform(replaceText(name))
                onView(withId(R.id.product_quantity_input)).perform(replaceText("2"), closeSoftKeyboard())
                onView(withId(R.id.save_product_button)).perform(click())

                onView(isRoot()).perform(waitForProduct(name))
                onView(allOf(withId(R.id.product_row_name), withText(name))).check(matches(isDisplayed()))
                onView(withId(R.id.share_list_button)).perform(click())

                Intents.intended(chooser)
                val shared =
                    IntentCompat.getParcelableExtra(
                        Intents.getIntents().single { it.action == Intent.ACTION_CHOOSER },
                        Intent.EXTRA_INTENT,
                        Intent::class.java,
                    )
                assertEquals(Intent.ACTION_SEND, shared?.action)
                assertEquals("text/plain", shared?.type)
                assertEquals("$title\n$name × 2", shared?.getStringExtra(Intent.EXTRA_TEXT))
            }
        } finally {
            Intents.release()
        }
    }

    private fun waitForProduct(name: String): ViewAction =
        object : ViewAction {
            override fun getConstraints(): Matcher<View> = isRoot()

            override fun getDescription() = "Wait for the saved product to appear"

            override fun perform(
                uiController: UiController,
                root: View,
            ) {
                val deadline = SystemClock.elapsedRealtime() + 10_000
                do {
                    val row = root.findViewById<TextView>(R.id.product_row_name)
                    if (row?.isShown == true && row.text.toString() == name) return
                    uiController.loopMainThreadForAtLeast(50)
                } while (SystemClock.elapsedRealtime() < deadline)
                throw AssertionError("Saved product did not appear: $name")
            }
        }
}
