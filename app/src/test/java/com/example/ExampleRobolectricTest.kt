package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.SanadUiState
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("سند", appName)
  }

  @Test
  fun `default sanad ui state matches prototype metrics`() {
    val state = SanadUiState()
    assertEquals(1250, state.safetyPoints)
    assertEquals(65, state.pointsProgressPercent)
    assertEquals(15, state.estimatedPaymentPoints)
    assertEquals(2000, state.savingsDeposited)
    assertEquals(5000, state.savingsGoal)
    assertEquals(40, state.savingsProgressPercent)
    assertEquals("#123456", state.policy.policyNumber)
  }
}
