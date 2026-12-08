package com.itq.agendaya;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.firebase.auth.FirebaseAuth;
import com.itq.agendaya.ui.auth.LoginActivity;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class LoginActivityEspressoTest {

    @BeforeClass
    public static void signOutBeforeClass() {
        FirebaseAuth.getInstance().signOut();
    }

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Before
    public void setUp() {
        FirebaseAuth.getInstance().signOut();
    }

    @Test
    public void testLoginViewsDisplayed() {
        onView(withId(R.id.etEmail)).check(matches(isDisplayed()));
        onView(withId(R.id.etPassword)).check(matches(isDisplayed()));
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()));
        onView(withId(R.id.btnRegisterLink)).check(matches(isDisplayed()));
    }

    @Test
    public void testDemoClienteChipPopulatesEmail() {
        onView(withId(R.id.chipDemoCliente)).perform(click());
        onView(withId(R.id.etEmail)).check(matches(withText("cliente@agendaya.com")));
    }

    @Test
    public void testNavigateToRegisterActivity() {
        onView(withId(R.id.btnRegisterLink)).perform(click());
        onView(withId(R.id.toggleRole)).check(matches(isDisplayed()));
    }
}
