package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.FeedbackMessage
import com.example.model.SanadRoutes
import com.example.ui.audio.LocalSanadSound
import com.example.ui.theme.SanadDeepTeal
import com.example.ui.theme.SanadError
import com.example.ui.theme.SanadErrorLight
import com.example.ui.theme.SanadGold
import com.example.ui.theme.SanadSuccess
import com.example.ui.theme.SanadSuccessLight
import com.example.ui.theme.SanadTurquoise
import com.example.ui.theme.SanadTurquoiseLight

@Composable
fun SanadLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    showHalo: Boolean = true
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (showHalo) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            )
        }
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val w = this.size.width
            val h = this.size.height

            // Shield outline
            val shieldPath = Path().apply {
                moveTo(w * 0.5f, h * 0.05f)
                lineTo(w * 0.90f, h * 0.20f)
                quadraticTo(w * 0.90f, h * 0.65f, w * 0.5f, h * 0.95f)
                quadraticTo(w * 0.10f, h * 0.65f, w * 0.10f, h * 0.20f)
                close()
            }

            drawPath(
                path = shieldPath,
                brush = Brush.verticalGradient(
                    colors = listOf(SanadTurquoise, Color(0xFF0E7C74))
                ),
                style = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
            )

            // Gold crescent / coin glow inside
            drawCircle(
                color = SanadGold,
                radius = w * 0.17f,
                center = Offset(w * 0.48f, h * 0.43f)
            )
            drawCircle(
                color = SanadDeepTeal,
                radius = w * 0.13f,
                center = Offset(w * 0.55f, h * 0.40f)
            )

            // Turquoise wave arc across lower shield
            val wavePath = Path().apply {
                moveTo(w * 0.22f, h * 0.62f)
                cubicTo(
                    w * 0.40f, h * 0.48f,
                    w * 0.60f, h * 0.74f,
                    w * 0.78f, h * 0.56f
                )
            }
            drawPath(
                path = wavePath,
                color = Color.White,
                style = Stroke(width = w * 0.075f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun TurquoiseWavesCanvas(
    modifier: Modifier = Modifier,
    phaseShift: Float = 0f
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val backWave = Path().apply {
            moveTo(0f, h * 0.42f)
            cubicTo(
                w * 0.28f, h * (0.24f + 0.04f * phaseShift),
                w * 0.68f, h * (0.62f - 0.04f * phaseShift),
                w, h * 0.36f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = backWave,
            color = SanadTurquoise.copy(alpha = 0.28f)
        )

        val frontWave = Path().apply {
            moveTo(0f, h * 0.58f)
            cubicTo(
                w * 0.34f, h * (0.76f - 0.05f * phaseShift),
                w * 0.70f, h * (0.42f + 0.05f * phaseShift),
                w, h * 0.62f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = frontWave,
            color = SanadTurquoise.copy(alpha = 0.45f)
        )
    }
}

@Composable
fun SanadTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    onOpenFlowNavigator: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.background,
    contentColor: Color = MaterialTheme.colorScheme.onBackground
) {
    val sound = LocalSanadSound.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(containerColor)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onBackClick != null) {
                IconButton(
                    onClick = {
                        sound?.speak("رجوع")
                        onBackClick()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .testTag("top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = contentColor
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
        }

        if (onOpenFlowNavigator != null) {
            Surface(
                onClick = {
                    sound?.speak("الشاشات")
                    onOpenFlowNavigator()
                },
                shape = RoundedCornerShape(50),
                color = SanadTurquoiseLight,
                modifier = Modifier.testTag("flow_switcher_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = "مسار الشاشات",
                        tint = SanadDeepTeal,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "الشاشات",
                        style = MaterialTheme.typography.labelMedium,
                        color = SanadDeepTeal
                    )
                }
            }
        }
    }
}

data class SanadNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun SanadBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        SanadNavItem(SanadRoutes.HOME, "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        SanadNavItem(SanadRoutes.PAYMENT, "الدفع", Icons.Filled.Payment, Icons.Outlined.Payment, "nav_payment"),
        SanadNavItem(SanadRoutes.SAVINGS, "الادخار", Icons.Filled.Savings, Icons.Outlined.Savings, "nav_savings"),
        SanadNavItem(SanadRoutes.PROFILE, "حسابي", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
    )

    val sound = LocalSanadSound.current
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    sound?.speak(item.label)
                    onNavigate(item.route)
                },
                modifier = Modifier.testTag(item.testTag),
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SanadDeepTeal,
                    selectedTextColor = SanadDeepTeal,
                    indicatorColor = SanadTurquoiseLight,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun SanadFeedbackDialog(
    feedback: FeedbackMessage?,
    primaryActionLabel: String = "حسناً",
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = feedback != null,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut()
    ) {
        if (feedback != null) {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                icon = {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(if (feedback.isSuccess) SanadSuccessLight else SanadErrorLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (feedback.isSuccess) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                            contentDescription = feedback.title,
                            tint = if (feedback.isSuccess) SanadSuccess else SanadError,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = feedback.title,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                text = {
                    Text(
                        text = feedback.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    val sound = LocalSanadSound.current
                    Button(
                        onClick = {
                            sound?.speak(primaryActionLabel)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (feedback.isSuccess) SanadDeepTeal else SanadError
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("feedback_confirm_button")
                    ) {
                        Text(primaryActionLabel, style = MaterialTheme.typography.labelLarge)
                    }
                },
                dismissButton = if (secondaryActionLabel != null && onSecondaryAction != null) {
                    {
                        val sound = LocalSanadSound.current
                        TextButton(
                            onClick = {
                                sound?.speak(secondaryActionLabel)
                                onDismiss()
                                onSecondaryAction()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feedback_secondary_button")
                        ) {
                            Text(
                                text = secondaryActionLabel,
                                color = SanadTurquoise,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                } else null
            )
        }
    }
}

data class PrototypeScreenEntry(
    val route: String,
    val title: String,
    val subtitle: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickUserFlowSheet(
    currentRoute: String,
    onSelectRoute: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val screens = listOf(
        PrototypeScreenEntry(SanadRoutes.SPLASH, "1. فتح التطبيق", "شعار سند وموجات تركوازية"),
        PrototypeScreenEntry(SanadRoutes.ONBOARDING, "2. شاشة المقدمة", "ادفع بسهولة، معاملاتك اليومية في مكان واحد"),
        PrototypeScreenEntry(SanadRoutes.LOGIN, "3. تسجيل الدخول", "أهلاً بعودتك — الهاتف وكلمة المرور"),
        PrototypeScreenEntry(SanadRoutes.HOME, "4. الصفحة الرئيسية", "بطاقة نقاط الأمان وشبكة الخدمات الأربع"),
        PrototypeScreenEntry(SanadRoutes.PAYMENT, "5. الدفع الإلكتروني", "اختيار المعاملة وكسب +15 نقطة"),
        PrototypeScreenEntry(SanadRoutes.SAVINGS, "6. الادخار الذكي", "هدف 5,000 ج.م والمودع 2,000 ج.م"),
        PrototypeScreenEntry(SanadRoutes.INSURANCE, "7. التأمين الصحي", "استبدال 1,000 نقطة بتغطية علاجية"),
        PrototypeScreenEntry(SanadRoutes.POLICY_DETAILS, "8. تفاصيل الوثيقة", "وثيقة #123456 النشطة وتواريخ التغطية"),
        PrototypeScreenEntry(SanadRoutes.PROFILE, "9. الملف الشخصي", "أنس أشرف وقائمة الحساب")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountBalanceWallet,
                    contentDescription = null,
                    tint = SanadTurquoise
                )
                Column {
                    Text(
                        text = "مسار تجربة سند (9 شاشات)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "انتقل مباشرة إلى أي شاشة لاستعراض التدفق الكامل",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.height(400.dp)
            ) {
                itemsIndexed(screens) { _, entry ->
                    val isCurrent = currentRoute == entry.route
                    val sound = LocalSanadSound.current
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                sound?.speak(entry.title)
                                onDismiss()
                                onSelectRoute(entry.route)
                            }
                            .testTag("flow_jump_${entry.route}"),
                        color = if (isCurrent) SanadTurquoiseLight else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isCurrent) SanadDeepTeal else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = entry.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isCurrent) {
                                Surface(
                                    color = SanadDeepTeal,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "الحالية",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentCredentialsDialog(
    summaryText: String,
    onVerify: (String, String) -> Boolean,
    onVerifiedSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val sound = LocalSanadSound.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(SanadTurquoiseLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = "تأكيد الهوية",
                    tint = SanadDeepTeal,
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        title = {
            Text(
                text = "تأكيد الدفع برقم الهاتف وكلمة المرور",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    color = SanadTurquoiseLight.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = summaryText,
                        style = MaterialTheme.typography.bodySmall,
                        color = SanadDeepTeal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it.filter { ch -> ch.isDigit() }.take(13)
                        errorMessage = null
                    },
                    label = { Text("رقم الهاتف المسجل") },
                    placeholder = { Text("أدخل رقم الهاتف") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.PhoneAndroid,
                            contentDescription = null,
                            tint = SanadTurquoise
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SanadTurquoise,
                        focusedLabelColor = SanadDeepTeal
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_auth_phone_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    label = { Text("كلمة المرور") },
                    placeholder = { Text("أدخل كلمة المرور") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = SanadTurquoise
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                val next = !passwordVisible
                                sound?.speak(if (next) "إظهار كلمة المرور" else "إخفاء كلمة المرور")
                                passwordVisible = next
                            }
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (passwordVisible) "إخفاء كلمة المرور" else "إظهار كلمة المرور"
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SanadTurquoise,
                        focusedLabelColor = SanadDeepTeal
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_auth_password_input")
                )

                if (errorMessage != null) {
                    Surface(
                        color = SanadErrorLight,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_auth_error")
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = SanadError,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (onVerify(phone, password)) {
                        onDismiss()
                        onVerifiedSuccess()
                    } else {
                        errorMessage = "رقم الهاتف أو كلمة المرور غير صحيحة! لا يمكن إتمام العملية."
                        sound?.speak("رقم الهاتف أو كلمة المرور غير صحيحة، لا يمكن إتمام العملية")
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SanadDeepTeal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("payment_auth_confirm_button")
            ) {
                Text("تأكيد وإتمام العملية", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    sound?.speak("إلغاء")
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payment_auth_cancel_button")
            ) {
                Text("إلغاء", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

