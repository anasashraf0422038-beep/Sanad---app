package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.DiscountCheckVoucher
import com.example.model.InsurancePackage
import com.example.model.SanadUiState
import com.example.model.defaultInsurancePackages
import com.example.ui.audio.LocalSanadSound
import com.example.ui.components.SanadTopBar
import com.example.ui.components.TurquoiseWavesCanvas
import com.example.ui.formatNumber
import com.example.ui.theme.SanadDeepTeal
import com.example.ui.theme.SanadDeepTealDark
import com.example.ui.theme.SanadGold
import com.example.ui.theme.SanadGoldDark
import com.example.ui.theme.SanadGoldLight
import com.example.ui.theme.SanadSuccess
import com.example.ui.theme.SanadSuccessLight
import com.example.ui.theme.SanadTurquoise
import com.example.ui.theme.SanadTurquoiseLight

@Composable
fun InsuranceScreen(
    uiState: SanadUiState,
    onRedeemPackage: (InsurancePackage) -> Unit,
    onOpenCheck: (DiscountCheckVoucher) -> Unit,
    onViewPolicyDetails: () -> Unit,
    onBackClick: () -> Unit,
    onOpenFlowNavigator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val packages = remember { defaultInsurancePackages() }
    val sound = LocalSanadSound.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SanadTopBar(
            title = "استبدال النقاط والمصالح",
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
            // Shield Illustration & Points Balance + Redeemed Points Summary
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_insurance_shield_1797084704028),
                        contentDescription = "درع التأمين والمصالح",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Available Points
                        Surface(
                            color = SanadDeepTeal,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("available_points_box")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = SanadGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "النقاط المتاحة",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                                Text(
                                    text = "${formatNumber(uiState.safetyPoints)} نقطة",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SanadGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        // Redeemed Points
                        Surface(
                            color = SanadTurquoiseLight,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("redeemed_points_box")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = null,
                                        tint = SanadDeepTeal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "النقاط المستبدلة",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SanadDeepTeal
                                    )
                                }
                                Text(
                                    text = "${formatNumber(uiState.redeemedPointsTotal)} نقطة",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SanadDeepTeal,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "استخدم نقاطك في التأمين أو أي مصلحة",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )

            // Packages (Insurance + Partner Authorities / Companies)
            packages.forEachIndexed { index, pkg ->
                val canAfford = uiState.safetyPoints >= pkg.pointsCost
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = if (index == 0) BorderStroke(1.5.dp, SanadTurquoise) else null,
                    tonalElevation = 2.dp,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("insurance_pkg_${pkg.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = if (pkg.isInsurancePolicy) SanadTurquoiseLight else SanadGoldLight,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (pkg.isInsurancePolicy) "تأمين صحي" else "خصم مصلحة / شركة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (pkg.isInsurancePolicy) SanadDeepTeal else SanadGoldDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = pkg.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = pkg.partnerCompany,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SanadTurquoise,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Surface(
                                color = SanadGoldLight,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = formatNumber(pkg.pointsCost),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = SanadGoldDark,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "نقطة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SanadGoldDark
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            pkg.highlights.forEach { bullet ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = SanadSuccess,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = bullet,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                sound?.speak("استبدال ${formatNumber(pkg.pointsCost)} نقطة")
                                onRedeemPackage(pkg)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (canAfford) SanadDeepTeal else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (canAfford) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("redeem_button_${pkg.id}")
                        ) {
                            Text(
                                text = "استبدال ${formatNumber(pkg.pointsCost)} نقطة واستخدامها الآن",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Issued Discount Checks List
            if (uiState.issuedChecks.isNotEmpty()) {
                Text(
                    text = "شيكات وأكواد الخصم الصادرة",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )

                uiState.issuedChecks.forEach { check ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, SanadGold.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                sound?.speak("عرض شيك الخصم")
                                onOpenCheck(check)
                            }
                            .testTag("issued_check_${check.discountCode}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SanadGoldLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ConfirmationNumber,
                                    contentDescription = null,
                                    tint = SanadGoldDark
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = check.serviceTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "كود: ${check.discountCode} · ${check.issuedAtLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = SanadSuccessLight,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "عرض الشيك",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SanadSuccess,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    sound?.speak("عرض تفاصيل الوثيقة")
                    onViewPolicyDetails()
                },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, SanadDeepTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("insurance_view_policy_button")
            ) {
                Text(
                    text = "عرض تفاصيل الوثيقة الحالية (${uiState.policy.policyNumber})",
                    style = MaterialTheme.typography.titleSmall,
                    color = SanadDeepTeal,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun DiscountCheckDialog(
    check: DiscountCheckVoucher,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val sound = LocalSanadSound.current
    var copied by remember(check.discountCode) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 520.dp)
                .testTag("discount_check_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                // Check Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(SanadDeepTealDark, SanadDeepTeal)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ReceiptLong,
                                    contentDescription = null,
                                    tint = SanadGold
                                )
                                Text(
                                    text = "شيك خصم معتمد · سند",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Surface(
                                color = SanadSuccess,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "تم الاستخدام",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "رقم الشيك: ${check.checkNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SanadTurquoiseLight
                        )
                    }
                }

                // Highlighted Discount Code Box
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = SanadGoldLight,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, SanadGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "كود الخصم لدى الشركة",
                                style = MaterialTheme.typography.labelLarge,
                                color = SanadGoldDark
                            )
                            Text(
                                text = check.discountCode,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    letterSpacing = 2.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = SanadDeepTeal,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("discount_check_code")
                            )
                            TextButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(check.discountCode))
                                    copied = true
                                    sound?.speak("تم نسخ الكود")
                                },
                                modifier = Modifier.testTag("copy_discount_code_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "نسخ الكود",
                                    tint = SanadDeepTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = if (copied) "تم نسخ الكود بنجاح" else "نسخ الكود",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SanadDeepTeal
                                )
                            }
                        }
                    }

                    // Check Information Rows
                    CheckDetailRow(Icons.Filled.Person, "اسم العميل", check.customerName)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    CheckDetailRow(Icons.Filled.Business, "الجهة / الشركة", check.partnerCompany)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    CheckDetailRow(Icons.Filled.LocalOffer, "الخدمة / الخصم", check.discountValue)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    CheckDetailRow(Icons.Filled.Star, "النقاط المستبدلة", "${formatNumber(check.pointsRedeemed)} نقطة")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    CheckDetailRow(Icons.Filled.AccessTime, "التاريخ والوقت", check.issuedAtLabel)

                    // Barcode graphic
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CheckBarcodeCanvas(
                                seed = check.discountCode,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            )
                            Text(
                                text = "قدّم هذا الشيك أو الكود لموظف الشركة لتطبيق الخصم فوراً",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                sound?.speak("مشاركة الشيك")
                                val shareBody = buildString {
                                    appendLine("شيك خصم معتمد · سند (SANAD)")
                                    appendLine("رقم الشيك: ${check.checkNumber}")
                                    appendLine("كود الخصم: ${check.discountCode}")
                                    appendLine("العميل: ${check.customerName}")
                                    appendLine("الشركة / الجهة: ${check.partnerCompany}")
                                    appendLine("الخصم / الخدمة: ${check.discountValue}")
                                    append("التاريخ والوقت: ${check.issuedAtLabel}")
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "شيك خصم سند ${check.discountCode}")
                                    putExtra(Intent.EXTRA_TEXT, shareBody)
                                }
                                context.startActivity(
                                    Intent.createChooser(intent, "مشاركة شيك الخصم")
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, SanadTurquoise),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("share_discount_check_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                tint = SanadDeepTeal,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = "مشاركة الشيك",
                                style = MaterialTheme.typography.titleSmall,
                                color = SanadDeepTeal,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                sound?.speak("إغلاق الشيك")
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SanadDeepTeal,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("close_discount_check_button")
                        ) {
                            Text("إغلاق", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckDetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SanadTurquoise,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun CheckBarcodeCanvas(
    seed: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barCount = 46
        val step = size.width / barCount
        for (i in 0 until barCount) {
            val chCode = seed[i % seed.length].code
            val factor = ((chCode * (i + 3)) % 5)
            if (factor != 0) {
                val barWidth = step * (if (factor % 2 == 0) 0.65f else 0.38f)
                drawRect(
                    color = SanadDeepTealDark,
                    topLeft = Offset(i * step, 0f),
                    size = Size(barWidth, size.height)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PolicyDetailsScreen(
    uiState: SanadUiState,
    onSharePolicy: () -> Unit,
    onBackClick: () -> Unit,
    onOpenFlowNavigator: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHospitalsSheet by remember { mutableStateOf(false) }
    val policy = uiState.policy
    val sound = LocalSanadSound.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SanadTopBar(
            title = "تفاصيل الوثيقة",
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
            // Digital Insurance Card
            Surface(
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 6.dp,
                color = SanadDeepTeal,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("policy_digital_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(SanadDeepTealDark, SanadDeepTeal, Color(0xFF136F68))
                            )
                        )
                ) {
                    TurquoiseWavesCanvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .align(Alignment.BottomCenter)
                    )

                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = SanadGold
                                )
                                Text(
                                    text = "وثيقة تأمين سند",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Surface(
                                color = SanadSuccess,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("policy_active_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                    Text(
                                        text = if (policy.isActive) "نشطة" else "منتهية",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "رقم الوثيقة",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                            Text(
                                text = policy.policyNumber,
                                style = MaterialTheme.typography.displayMedium,
                                color = SanadGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "حامل الوثيقة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = policy.holderName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "الحد السنوي",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = policy.coverageLimit,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Detailed Breakdown Card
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
                    Text(
                        text = "بيانات التغطية التأمينية",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    PolicyDetailRow(
                        icon = Icons.Filled.HealthAndSafety,
                        label = "نوع التغطية",
                        value = policy.coverageTitle
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    PolicyDetailRow(
                        icon = Icons.Filled.CalendarMonth,
                        label = "تاريخ البداية",
                        value = policy.startDate
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    PolicyDetailRow(
                        icon = Icons.Filled.CalendarMonth,
                        label = "تاريخ الانتهاء",
                        value = policy.endDate
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    PolicyDetailRow(
                        icon = Icons.Filled.Shield,
                        label = "الحالة",
                        value = if (policy.isActive) "نشطة ومغطاة بالكامل" else "غير مفعّلة",
                        valueColor = SanadSuccess
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        sound?.speak("المستشفيات المعتمدة")
                        showHospitalsSheet = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SanadDeepTeal,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("policy_hospitals_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalHospital,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("المستشفيات المعتمدة", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = {
                        sound?.speak("مشاركة البطاقة")
                        onSharePolicy()
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, SanadTurquoise),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("policy_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        tint = SanadDeepTeal,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "مشاركة البطاقة",
                        style = MaterialTheme.typography.labelLarge,
                        color = SanadDeepTeal
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showHospitalsSheet) {
        val hospitals = listOf(
            "مستشفى السلام الدولي — المعادي (تغطية 100%)",
            "مستشفى دار الفؤاد — 6 أكتوبر والمهندسين",
            "المستشفى السعودي الألماني — مصر الجديدة",
            "معامل المختبر والبرج — كافة الفروع"
        )
        ModalBottomSheet(
            onDismissRequest = { showHospitalsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "الشبكة الطبية المعتمدة",
                    style = MaterialTheme.typography.titleLarge,
                    color = SanadDeepTeal,
                    fontWeight = FontWeight.Bold
                )
                hospitals.forEach { hospital ->
                    Surface(
                        color = SanadTurquoiseLight.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalHospital,
                                contentDescription = null,
                                tint = SanadDeepTeal
                            )
                            Text(
                                text = hospital,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PolicyDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SanadTurquoiseLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SanadDeepTeal,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = valueColor,
            fontWeight = FontWeight.Bold
        )
    }
}
