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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.SanadRoutes
import com.example.model.SanadUiState
import com.example.ui.audio.LocalSanadSound
import com.example.ui.formatNumber
import com.example.ui.theme.SanadDeepTeal
import com.example.ui.theme.SanadDeepTealDark
import com.example.ui.theme.SanadError
import com.example.ui.theme.SanadErrorLight
import com.example.ui.theme.SanadGold
import com.example.ui.theme.SanadTurquoise
import com.example.ui.theme.SanadTurquoiseLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: SanadUiState,
    onNavigate: (String) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onTogglePreferences: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onResetDemo: () -> Unit,
    onLogout: () -> Unit,
    onOpenFlowNavigator: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    val sound = LocalSanadSound.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Curved Profile Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(SanadDeepTealDark, SanadDeepTeal))
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                IconButton(
                    onClick = {
                        sound?.speak("مسار الشاشات")
                        onOpenFlowNavigator()
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("profile_flow_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = "مسار الشاشات",
                        tint = Color.White
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(SanadTurquoise),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.userName.firstOrNull()?.toString() ?: "أ",
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = uiState.userName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = uiState.userPhone,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = SanadGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "عضو سند الذهبي · ${formatNumber(uiState.safetyPoints)} نقطة",
                                style = MaterialTheme.typography.labelLarge,
                                color = SanadGold
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "قائمة الحساب",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Filled.Person,
                            title = "بياناتي الشخصية",
                            subtitle = "تعديل الاسم ورقم الهاتف",
                            testTag = "profile_edit_row",
                            onClick = { showEditDialog = true }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ProfileMenuRow(
                            icon = Icons.Filled.Description,
                            title = "وثيقتي التأمينية",
                            subtitle = "رقم ${uiState.policy.policyNumber} · نشطة",
                            testTag = "profile_policy_row",
                            onClick = { onNavigate(SanadRoutes.POLICY_DETAILS) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ProfileMenuRow(
                            icon = Icons.Filled.History,
                            title = "سجل المعاملات والنقاط",
                            subtitle = "${uiState.transactions.size} عمليات مسجلة",
                            testTag = "profile_history_row",
                            onClick = { showHistorySheet = true }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ProfileMenuRow(
                            icon = Icons.Filled.Explore,
                            title = "مسار الشاشات السريع",
                            subtitle = "التنقل المباشر بين الشاشات التسع",
                            testTag = "profile_flow_row",
                            onClick = onOpenFlowNavigator
                        )
                    }
                }

                // Preferences card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileSwitchRow(
                            icon = Icons.Filled.VolumeUp,
                            title = "أصوات الأزرار",
                            checked = uiState.soundEnabled,
                            onCheckedChange = {
                                if (it) {
                                    sound?.enabled = true
                                    sound?.speak("تفعيل أصوات الأزرار")
                                }
                                onTogglePreferences(uiState.notificationsEnabled, uiState.biometricEnabled, uiState.darkThemeEnabled, it)
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ProfileSwitchRow(
                            icon = Icons.Filled.NotificationsActive,
                            title = "إشعارات النقاط والفواتير",
                            checked = uiState.notificationsEnabled,
                            onCheckedChange = {
                                sound?.speak("إشعارات النقاط والفواتير")
                                onTogglePreferences(it, uiState.biometricEnabled, uiState.darkThemeEnabled, uiState.soundEnabled)
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ProfileSwitchRow(
                            icon = Icons.Filled.Fingerprint,
                            title = "الدخول بالبصمة",
                            checked = uiState.biometricEnabled,
                            onCheckedChange = {
                                sound?.speak("الدخول بالبصمة")
                                onTogglePreferences(uiState.notificationsEnabled, it, uiState.darkThemeEnabled, uiState.soundEnabled)
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ProfileSwitchRow(
                            icon = Icons.Filled.DarkMode,
                            title = "المظهر الداكن",
                            checked = uiState.darkThemeEnabled,
                            onCheckedChange = {
                                sound?.speak("المظهر الداكن")
                                onTogglePreferences(uiState.notificationsEnabled, uiState.biometricEnabled, it, uiState.soundEnabled)
                            }
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        sound?.speak("إعادة ضبط بيانات التجربة")
                        onResetDemo()
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("profile_reset_demo_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = null,
                        tint = SanadDeepTeal,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "إعادة ضبط بيانات التجربة",
                        style = MaterialTheme.typography.titleSmall,
                        color = SanadDeepTeal
                    )
                }

                // Logout button
                Button(
                    onClick = {
                        sound?.speak("تسجيل الخروج")
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SanadErrorLight,
                        contentColor = SanadError
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("profile_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "تسجيل الخروج",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(uiState.userName) }
        var phoneInput by remember { mutableStateOf(uiState.userPhone) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("تعديل البيانات الشخصية") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("الاسم الكامل") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it.filter { ch -> ch.isDigit() }.take(13) },
                        label = { Text("رقم الهاتف") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        sound?.speak("حفظ")
                        onUpdateProfile(nameInput, phoneInput)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SanadDeepTeal)
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    sound?.speak("إلغاء")
                    showEditDialog = false
                }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "سجل المعاملات والنقاط",
                    style = MaterialTheme.typography.titleLarge,
                    color = SanadDeepTeal,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.height(360.dp)
                ) {
                    items(uiState.transactions, key = { it.id }) { tx ->
                        TransactionRowCard(transaction = tx)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    val sound = LocalSanadSound.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                sound?.speak(title)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SanadTurquoiseLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = SanadDeepTeal,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProfileSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SanadTurquoiseLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = SanadDeepTeal,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SanadTurquoise
            )
        )
    }
}
