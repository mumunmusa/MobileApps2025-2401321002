package bg.uni_plovdiv.fmi.tapetransfer

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AddCassetteTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun loggedInUser_canAddNewCassette() {
        loginAsAdminIfNeeded()

        val clientName = "Espresso Test ${System.currentTimeMillis() % 10_000}"

        onView(withId(R.id.fabNewOrder)).perform(click())
        onView(withId(R.id.editClientName)).perform(replaceText(clientName), closeSoftKeyboard())
        onView(withId(R.id.chipSvhs)).perform(scrollTo(), click())
        onView(withId(R.id.editDuration)).perform(scrollTo(), replaceText("90"), closeSoftKeyboard())
        onView(withId(R.id.buttonSave)).perform(scrollTo(), click())

        onView(withText(clientName)).check(matches(isDisplayed()))
    }

    private fun loginAsAdminIfNeeded() {
        Thread.sleep(SESSION_CHECK_DELAY)

        val isOnLoginScreen = try {
            onView(withId(R.id.buttonLogin)).check(matches(isDisplayed()))
            true
        } catch (error: Throwable) {
            false
        }
        if (!isOnLoginScreen) return

        onView(withId(R.id.editUsername)).perform(replaceText("admin"))
        onView(withId(R.id.editPassword)).perform(replaceText("Admin123"), closeSoftKeyboard())
        onView(withId(R.id.buttonLogin)).perform(click())
        Thread.sleep(LOGIN_DELAY)
    }

    companion object {
        private const val SESSION_CHECK_DELAY = 1_500L
        private const val LOGIN_DELAY = 2_500L
    }
}
