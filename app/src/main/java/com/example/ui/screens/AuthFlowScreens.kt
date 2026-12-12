package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.audio.LocalSanadSound
import com.example.ui.components.SanadLogoMark
import com.example.ui.components.TurquoiseWavesCanvas
import com.example.ui.theme.SanadDeepTeal
import com.example.ui.theme.SanadDeepTealDark
import com.example.ui.theme.SanadGold
import com.example.ui.theme.SanadTurquoise
import com.example.ui.theme.SanadTurquoiseLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    onOpenFlowNavigator: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_waves")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_phase"
    )

    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsStateCompat(visible)

    LaunchedEffect(Unit) {
        visible = true
        delay(2200)
        onFinished()
    }

    val sound = LocalSanadSound.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SanadDeepTealDark, SanadDeepTeal, Color(0xFF0E645E))
                )
            )
            .clickable {
                sound?.speak("سند")
                onFinished()
            }
            .testTag("splash_screen")
    ) {
        // Bottom flowing turquoise waves
        TurquoiseWavesCanvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .align(Alignment.BottomCenter),
            phaseShift = wavePhase
        )

        // Subtle quick-jump button in top corner
        IconButton(
            onClick = {
                sound?.speak("مسار الشاشات")
                onOpenFlowNavigator()
            },
            modifier = Modifier
                .statusBarsPadding()
                .padding(16.dp)
                .align(Alignment.TopEnd)
                .testTag("splash_flow_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Explore,
                contentDescription = "عرض مسار الشاشات",
                tint = Color.White.copy(alpha = 0.8f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SanadLogoMark(size = 116.dp)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "سند",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "SANAD",
                style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 5.sp),
                color = SanadTurquoiseLight
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "Pay  ·  Save  ·  Protect",
                    style = MaterialTheme.typography.titleMedium,
                    color = SanadGold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = "اضغط للمتابعة",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun animateFloatAsStateCompat(visible: Boolean): androidx.compose.runtime.State<Float> {
    return androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(700),
        label = "splash_alpha"
    )
}

private data class OnboardingPage(
    val title: String,
    val description: String,
    val imageRes: Int,
    val tag: String
)

@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit,
    onOpenFlowNavigator: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPage(
                title = "ادفع بسهولة، معاملاتك اليومية في مكان واحد",
                description = "سدد فواتيرك ومشترياتك بضغطة واحدة واكسب نقاط أمان فورية مع كل معاملة مالية.",
                imageRes = R.drawable.img_onboarding_pay_1797084700791,
                tag = "الدفع الإلكتروني"
            ),
            OnboardingPage(
                title = "ادّخر لأهدافك بذكاء وانتظام",
                description = "أنشئ حصالتك الرقمية، حدد هدفك المالي، وتابع نسبة إنجازك خطوة بخطوة مع مكافآت إضافية.",
                imageRes = R.drawable.img_savings_piggy_1797084702425,
                tag = "الادخار الذكي"
            ),
            OnboardingPage(
                title = "حوّل نقاطك إلى تأمين صحي يحميك",
                description = "استبدل نقاط الأمان بتغطية للمصاريف العلاجية واحتفظ بوثيقتك الرقمية نشطة دائماً.",
                imageRes = R.drawable.img_insurance_shield_1797084704028,
                tag = "التأمين والحماية"
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val coroutineScope = rememberCoroutineScope()
    val sound = LocalSanadSound.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        sound?.speak("تخطي")
                        onGetStarted()
                    },
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = "تخطي",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = {
                        sound?.speak("مسار الشاشات")
                        onOpenFlowNavigator()
                    },
                    modifier = Modifier.testTag("onboarding_flow_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = "مسار الشاشات",
                        tint = SanadDeepTeal
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val page = pages[pageIndex]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = SanadTurquoiseLight,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = page.tag,
                            style = MaterialTheme.typography.labelLarge,
                            color = SanadDeepTeal,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    ) {
                        Image(
                            painter = painterResource(id = page.imageRes),
                            contentDescription = page.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = page.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }

            // Dot indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                repeat(pages.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 28.dp else 10.dp,
                        label = "dot_width"
                    )
                    Box(
                        modifier = Modifier
                            .height(10.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(if (isSelected) SanadTurquoise else MaterialTheme.colorScheme.outline)
                    )
                }
            }

            val isLastPage = pagerState.currentPage == pages.lastIndex
            Button(
                onClick = {
                    sound?.speak(if (isLastPage) "ابدأ الآن" else "التالي")
                    if (isLastPage) {
                        onGetStarted()
                    } else {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SanadDeepTeal,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_next_button")
            ) {
                AnimatedContent(targetState = isLastPage, label = "cta_text") { last ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (last) "ابدأ الآن" else "التالي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun LoginScreen(
    initialPhone: String,
    onLoginClick: (String, String) -> Unit,
    onForgotPasswordClick: () -> Unit,
    onOpenFlowNavigator: () -> Unit
) {
    var phone by remember(initialPhone) { mutableStateOf(initialPhone) }
    var password by remember { mutableStateOf("123456") }
    var passwordVisible by remember { mutableStateOf(false) }
    val sound = LocalSanadSound.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Deep teal header with wave
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SanadDeepTealDark, SanadDeepTeal)
                        )
                    )
            ) {
                TurquoiseWavesCanvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .align(Alignment.BottomCenter)
                )

                IconButton(
                    onClick = {
                        sound?.speak("مسار الشاشات")
                        onOpenFlowNavigator()
                    },
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(12.dp)
                        .align(Alignment.TopEnd)
                        .testTag("login_flow_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = "مسار الشاشات",
                        tint = Color.White
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .statusBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SanadLogoMark(size = 72.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "سند · SANAD",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Form surface overlapping softly
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 16.dp, bottom = 24.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column {
                        Text(
                            text = "أهلاً بعودتك",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "سجّل الدخول إلى حسابك لمتابعة نقاط الأمان والادخار",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { input -> phone = input.filter { it.isDigit() }.take(13) },
                        label = { Text("رقم الهاتف") },
                        placeholder = { Text("01012345678") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.PhoneAndroid,
                                contentDescription = null,
                                tint = SanadTurquoise
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SanadTurquoise,
                            focusedLabelColor = SanadDeepTeal
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_phone_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("كلمة المرور") },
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
                                    val nextVisible = !passwordVisible
                                    sound?.speak(if (nextVisible) "إظهار كلمة المرور" else "إخفاء كلمة المرور")
                                    passwordVisible = nextVisible
                                },
                                modifier = Modifier.testTag("toggle_password_visibility")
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
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SanadTurquoise,
                            focusedLabelColor = SanadDeepTeal
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                sound?.speak("نسيت كلمة المرور")
                                onForgotPasswordClick()
                            },
                            modifier = Modifier.testTag("forgot_password_button")
                        ) {
                            Text(
                                text = "نسيت كلمة المرور؟",
                                style = MaterialTheme.typography.labelLarge,
                                color = SanadTurquoise
                            )
                        }
                    }

                    Button(
                        onClick = {
                            sound?.speak("تسجيل الدخول")
                            onLoginClick(phone, password)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SanadDeepTeal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("login_submit_button")
                    ) {
                        Text(
                            text = "تسجيل الدخول",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        color = SanadTurquoiseLight.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "حساب تجريبي جاهز: أنس أشرف · اضغط تسجيل الدخول للمتابعة فوراً",
                            style = MaterialTheme.typography.bodySmall,
                            color = SanadDeepTeal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
