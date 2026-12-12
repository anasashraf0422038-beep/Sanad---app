package com.example

import com.example.model.PaymentCategory
import com.example.model.SanadUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun default_sanad_ui_state_matches_prototype_metrics() {
    val state = SanadUiState()
    assertEquals(50_000, state.walletBalance)
    assertEquals(50, state.topUpBalance)
    assertEquals(1250, state.safetyPoints)
    assertEquals(65, state.pointsProgressPercent)
    assertEquals(15, state.estimatedPaymentPoints)
    assertEquals(2000, state.savingsDeposited)
    assertEquals(5000, state.savingsGoal)
    assertEquals(40, state.savingsProgressPercent)
    assertEquals("#123456", state.policy.policyNumber)
    assertEquals("أنس أشرف", state.userName)
    assertEquals(PaymentCategory.BILL, state.selectedPaymentCategory)
  }

  @Test
  fun payment_points_scale_with_amount() {
    val state200 = SanadUiState(paymentAmountText = "200")
    val state400 = SanadUiState(paymentAmountText = "400")
    assertEquals(15, state200.estimatedPaymentPoints)
    assertEquals(30, state400.estimatedPaymentPoints)
  }
}
