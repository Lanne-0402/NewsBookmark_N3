package com.ptithcm.newsbookmark_n3;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.swipeRight;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isNotChecked;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.ptithcm.newsbookmark_n3.activity.LoginActivity;
import com.ptithcm.newsbookmark_n3.activity.MainActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LoginNavigationTest {
    private SharedPreferences preferences;
    private boolean previousValue;
    private boolean hadPreference;

    @Before
    public void resetRememberChoice() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        preferences = context.getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
        hadPreference = preferences.contains(LoginActivity.KEY_REMEMBER_LOGIN);
        previousValue = preferences.getBoolean(LoginActivity.KEY_REMEMBER_LOGIN, false);
        preferences.edit().remove(LoginActivity.KEY_REMEMBER_LOGIN).commit();
    }

    @After
    public void restoreRememberChoice() {
        SharedPreferences.Editor editor = preferences.edit();
        if (hadPreference) {
            editor.putBoolean(LoginActivity.KEY_REMEMBER_LOGIN, previousValue);
        } else {
            editor.remove(LoginActivity.KEY_REMEMBER_LOGIN);
        }
        editor.commit();
    }

    @Test
    public void validatesLoginRemembersChoiceAndLogsOut() {
        try (ActivityScenario<LoginActivity> scenario = launchFresh(LoginActivity.class)) {
            onView(withId(R.id.btnLogin)).perform(scrollTo(), click());
            onView(withId(R.id.edtUsername)).check(matches(hasErrorText("Vui lòng nhập tài khoản")));
            onView(withId(R.id.edtUsername)).perform(scrollTo(), replaceText("admin"));
            onView(withId(R.id.edtPassword)).perform(scrollTo(), replaceText("wrong"), closeSoftKeyboard());
            onView(withId(R.id.btnLogin)).perform(scrollTo(), click());
            onView(withId(R.id.edtPassword)).check(matches(hasErrorText("Tài khoản hoặc mật khẩu chưa đúng")));

            onView(withId(R.id.edtPassword)).perform(replaceText("123456"), closeSoftKeyboard());
            onView(withId(R.id.cbRemember)).check(matches(isNotChecked()));
            onView(withId(R.id.cbRemember)).perform(scrollTo(), click()).check(matches(isChecked()));
            onView(withId(R.id.btnLogin)).perform(scrollTo(), click());
            onView(withId(R.id.txtPageTitle)).check(matches(withText(R.string.home_title)));
            assertTrue(preferences.getBoolean(LoginActivity.KEY_REMEMBER_LOGIN, false));
        }
        try (ActivityScenario<LoginActivity> reopened = launchFresh(LoginActivity.class)) {
            onView(withId(R.id.bottomNavigation)).check(matches(isDisplayed()));
            onView(withId(R.id.navCategory)).perform(click());
            onView(withId(R.id.btnLogout)).perform(scrollTo(), click());
            onView(withId(android.R.id.button1)).perform(click());
            onView(withId(R.id.edtUsername)).check(matches(isDisplayed()));
            assertFalse(preferences.getBoolean(LoginActivity.KEY_REMEMBER_LOGIN, false));
        }
    }

    @Test
    public void uncheckedRememberShowsLoginOnNextLaunch() {
        try (ActivityScenario<LoginActivity> scenario = launchFresh(LoginActivity.class)) {
            onView(withId(R.id.edtUsername)).perform(scrollTo(), replaceText("admin"));
            onView(withId(R.id.edtPassword)).perform(scrollTo(), replaceText("123456"), closeSoftKeyboard());
            onView(withId(R.id.btnLogin)).perform(scrollTo(), click());
            onView(withId(R.id.bottomNavigation)).check(matches(isDisplayed()));
            assertFalse(preferences.getBoolean(LoginActivity.KEY_REMEMBER_LOGIN, false));
        }
        try (ActivityScenario<LoginActivity> reopened = launchFresh(LoginActivity.class)) {
            onView(withId(R.id.edtUsername)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void tabsStayInSyncAfterSwipingAndRecreatingActivity() {
        try (ActivityScenario<MainActivity> scenario = launchFresh(MainActivity.class)) {
            onView(withId(R.id.navCategory)).perform(click());
            onView(withId(R.id.txtPageTitle)).check(matches(withText(R.string.category_title)));
            scenario.recreate();
            onView(withId(R.id.txtPageTitle)).check(matches(withText(R.string.category_title)));
            scenario.onActivity(activity ->
                    assertEquals(3, activity.getSupportFragmentManager().getFragments().size()));
            onView(withId(R.id.viewPager)).perform(swipeRight());
            onView(withId(R.id.txtPageTitle)).check(matches(withText(R.string.bookmark_title)));
            onView(withId(R.id.navHome)).perform(click());
            onView(withId(R.id.spNewsCategory)).check(matches(isDisplayed()));
        }
    }

    private <A extends Activity> ActivityScenario<A> launchFresh(Class<A> activityClass) {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent intent = new Intent(context, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return ActivityScenario.launch(intent);
    }
}
