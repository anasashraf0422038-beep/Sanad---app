package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.PaymentCategory
import com.example.model.SanadUiState
import com.example.ui.audio.LocalSanadSound
import com.example.ui.components.SanadTopBar
import com.example.ui.formatNumber
import com.example.ui.theme.SanadDeepTeal
import com.example.ui.theme.SanadGold
import com.example.ui.theme.SanadGoldDark
import com.example.ui.theme.SanadGoldLight
import com.example.ui.theme.SanadTurquoise
import com.example.ui.theme.SanadTurquoiseLight

@Composable
fun PaymentScreen(
    uiState: SanadUiState,
    onSelectCategory: (PaymentCategory) -> Unit,
    onAmountChange: (String) -> Unit,
    onRecipientChange: (String) -> Unit,
    onConfirmPayment: () -> Unit,
    onBackClick: () -> Unit,
    onOpenFlowNavigator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quickAmounts = listOf("100", "200", "500", "1000")
    val sound = LocalSanadSound.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SanadTopBar(
            title = "الدفع الإلكتروني",
            onBackClick = onBackClick,
            onOpenFlowNavigator = onOpenFlowNavigator
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Available Wallet Balance Banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SanadTurquoiseLight.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, SanadTurquoise.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payment_wallet_balance_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalanceWallet,
                            contentDescription = null,
                            tint = SanadDeepTeal,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "المبلغ المتاح معك",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanadDeepTeal,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "${formatNumber(uiState.walletBalance)} ج.م",
                        style = MaterialTheme.typography.titleMedium,
                        color = SanadDeepTeal,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Transaction Type Selection
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "اختر نوع المعاملة",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(PaymentCategory.entries) { category ->
                        val selected = uiState.selectedPaymentCategory == category
                        PaymentCategoryCard(
                            category = category,
                            icon = categoryIcon(category),
                            selected = selected,
                            onClick = { onSelectCategory(category) }
                        )
                    }
                }
            }

            // Amount & Recipient Form Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.selectedPaymentCategory.subtitleAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanadDeepTeal,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (uiState.selectedPaymentCategory == PaymentCategory.TOP_UP) {
                            Surface(
                                color = SanadTurquoiseLight,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("topup_balance_chip")
                            ) {
                                Text(
                                    text = "رصيدك: ${formatNumber(uiState.topUpBalance)} ج.م",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SanadDeepTeal,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uiState.paymentRecipientText,
                        onValueChange = onRecipientChange,
                        label = { Text("رقم الحساب أو مرجع الخدمة") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = SanadTurquoise
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SanadTurquoise,
                            focusedLabelColor = SanadDeepTeal
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_recipient_input")
                    )

                    OutlinedTextField(
                        value = uiState.paymentAmountText,
                        onValueChange = onAmountChange,
                        label = { Text("المبلغ (ج.م)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Payments,
                                contentDescription = null,
                                tint = SanadTurquoise
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SanadTurquoise,
                            focusedLabelColor = SanadDeepTeal
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_amount_input")
                    )

                    // Quick Amount Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickAmounts.forEach { preset ->
                            val active = uiState.paymentAmountText == preset
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) SanadDeepTeal else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        sound?.speak("$preset جنيه")
                                        onAmountChange(preset)
                                    }
                                    .testTag("quick_amount_$preset")
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$preset ج.م",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Reward Points Preview Card ("تستحق على +15 نقطة")
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanadGoldLight,
                border = BorderStroke(1.dp, SanadGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payment_points_banner")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SanadGold.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stars,
                            contentDescription = null,
                            tint = SanadGoldDark,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تستحق على +${uiState.estimatedPaymentPoints} نقطة",
                            style = MaterialTheme.typography.titleMedium,
                            color = SanadGoldDark,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "تُضاف نقاط الأمان فور تأكيد المعاملة ويمكن استبدالها بالتأمين الصحي.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SanadDeepTeal
                        )
                    }
                }
            }

            Button(
                onClick = {
                    sound?.speak("تأكيد الدفع")
                    onConfirmPayment()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SanadDeepTeal,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("confirm_payment_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "تأكيد الدفع (${uiState.paymentAmountText.ifBlank { "0" }} ج.م)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PaymentCategoryCard(
    category: PaymentCategory,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val sound = LocalSanadSound.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) SanadDeepTeal else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = if (selected) 4.dp else 1.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable {
                sound?.speak(category.titleAr)
                onClick()
            }
            .testTag("payment_category_${category.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (selected) Color.White.copy(alpha = 0.18f) else SanadTurquoiseLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = category.titleAr,
                    tint = if (selected) Color.White else SanadDeepTeal,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = category.titleAr,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun categoryIcon(category: PaymentCategory): ImageVector = when (category) {
    PaymentCategory.BILL -> Icons.Filled.Bolt
    PaymentCategory.TRANSFER -> Icons.Filled.Send
    PaymentCategory.TOP_UP -> Icons.Filled.PhoneIphone
    PaymentCategory.MERCHANT -> Icons.Filled.LocalHospital
}
