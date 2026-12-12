package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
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
fun SavingsScreen(
    uiState: SanadUiState,
    onDeposit: (Int) -> Unit,
    onUpdateGoal: (Int) -> Unit,
    onBackClick: () -> Unit,
    onOpenFlowNavigator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = uiState.savingsProgress,
        animationSpec = tween(700),
        label = "savings_progress"
    )
    var customDepositText by remember { mutableStateOf("250") }
    var showEditGoalDialog by remember { mutableStateOf(false) }
    val sound = LocalSanadSound.current

    val remainingAmount = (uiState.savingsGoal - uiState.savingsDeposited).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SanadTopBar(
            title = "الادخار الذكي",
            onBackClick = onBackClick,
            onOpenFlowNavigator = onOpenFlowNavigator
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Piggy Bank Hero Card
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFFF2FAF9),
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_savings_piggy_1797084702425),
                        contentDescription = "حصالة الادخار",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "صندوق الطوارئ والعائلة",
                                style = MaterialTheme.typography.titleLarge,
                                color = SanadDeepTeal,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "كل إيداع يمنحك نقاط أمان إضافية",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                sound?.speak("تعديل الهدف")
                                showEditGoalDialog = true
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("edit_savings_goal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "تعديل الهدف",
                                tint = SanadDeepTeal
                            )
                        }
                    }
                }
            }

            // Goal & Progress Card (Goal: 5,000 | Progress: 40% | Deposited: 2,000)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("savings_progress_card")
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
                        Column {
                            Text(
                                text = "المبلغ المودع",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${formatNumber(uiState.savingsDeposited)} ج.م",
                                style = MaterialTheme.typography.headlineMedium,
                                color = SanadDeepTeal,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Surface(
                            color = SanadGoldLight,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${uiState.savingsProgressPercent}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = SanadGoldDark,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "الهدف",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${formatNumber(uiState.savingsGoal)} ج.م",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Progress track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(14.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(SanadDeepTeal, SanadTurquoise, SanadGold)
                                    )
                                )
                        )
                    }

                    Text(
                        text = if (remainingAmount > 0) {
                            "متبقي ${formatNumber(remainingAmount)} ج.م للوصول إلى هدفك"
                        } else {
                            "مبارك! لقد حققت هدف الادخار بالكامل"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SanadTurquoise,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Deposit Controls
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "أضف مبلغاً إلى حصالتك",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = SanadTurquoiseLight,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("savings_wallet_balance_chip")
                        ) {
                            Text(
                                text = "المتاح: ${formatNumber(uiState.walletBalance)} ج.م",
                                style = MaterialTheme.typography.labelMedium,
                                color = SanadDeepTeal,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(250, 500, 1000).forEach { amount ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SanadTurquoiseLight,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        sound?.speak("$amount جنيه")
                                        customDepositText = amount.toString()
                                    }
                                    .testTag("savings_preset_$amount")
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+$amount ج.م",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SanadDeepTeal
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = customDepositText,
                        onValueChange = { input -> customDepositText = input.filter { it.isDigit() }.take(6) },
                        label = { Text("مبلغ الإيداع (ج.م)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Savings,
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
                            .testTag("savings_deposit_input")
                    )

                    Button(
                        onClick = {
                            sound?.speak("إيداع الآن")
                            val amount = customDepositText.toIntOrNull() ?: 0
                            if (amount > 0) onDeposit(amount)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SanadDeepTeal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("savings_deposit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "إيداع الآن",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showEditGoalDialog) {
        var goalInput by remember { mutableStateOf(uiState.savingsGoal.toString()) }
        AlertDialog(
            onDismissRequest = { showEditGoalDialog = false },
            title = { Text("تعديل هدف الادخار") },
            text = {
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { goalInput = it.filter { ch -> ch.isDigit() }.take(7) },
                    label = { Text("الهدف الجديد (ج.م)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        sound?.speak("حفظ")
                        val parsed = goalInput.toIntOrNull() ?: uiState.savingsGoal
                        if (parsed >= 500) {
                            onUpdateGoal(parsed)
                        }
                        showEditGoalDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SanadDeepTeal)
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    sound?.speak("إلغاء")
                    showEditGoalDialog = false
                }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
