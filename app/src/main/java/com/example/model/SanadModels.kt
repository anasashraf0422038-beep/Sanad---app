package com.example.model

object SanadRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val HOME = "home"
    const val PAYMENT = "payment"
    const val SAVINGS = "savings"
    const val INSURANCE = "insurance"
    const val POLICY_DETAILS = "policy_details"
    const val PROFILE = "profile"
}

enum class PaymentCategory(val titleAr: String, val subtitleAr: String, val defaultRef: String) {
    BILL("دفع فاتورة", "كهرباء، مياه، أو إنترنت", "فاتورة كهرباء - 849201"),
    TRANSFER("تحويل مالي", "تحويل فوري لمحفظة أو حساب", "حساب بنكي - 441092"),
    TOP_UP("شحن رصيد", "اتصالات وباقات شهرية", "01098765432"),
    MERCHANT("دفع لمقدم خدمة", "متاجر وصيدليات ومراكز طبية", "صيدلية الشفاء - #308")
}

data class SanadTransaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val amountLabel: String,
    val pointsDelta: Int,
    val timestampLabel: String,
    val isPositivePoints: Boolean = true
)

data class InsurancePackage(
    val id: String,
    val title: String,
    val subtitle: String,
    val partnerCompany: String,
    val discountLabel: String,
    val codePrefix: String,
    val pointsCost: Int,
    val coverageLimit: String,
    val durationLabel: String,
    val isInsurancePolicy: Boolean,
    val highlights: List<String>
)

data class DiscountCheckVoucher(
    val checkNumber: String,
    val discountCode: String,
    val customerName: String,
    val customerPhone: String,
    val serviceTitle: String,
    val partnerCompany: String,
    val pointsRedeemed: Int,
    val discountValue: String,
    val issuedAtLabel: String,
    val isInsurancePolicy: Boolean
)

data class PolicyInfo(
    val policyNumber: String = "#123456",
    val coverageTitle: String = "تغطية المصاريف العلاجية الشاملة",
    val coverageLimit: String = "50,000 ج.م",
    val startDate: String = "2026/01/01",
    val endDate: String = "2026/12/31",
    val isActive: Boolean = true,
    val redeemedPoints: Int = 1000,
    val holderName: String = "أنس أشرف"
)

data class SanadUiState(
    val userName: String = "أنس أشرف",
    val userPhone: String = "01012345678",
    val registeredPassword: String = "123456",
    val hasRegisteredCredentials: Boolean = false,
    val isLoggedIn: Boolean = false,
    val safetyPoints: Int = 1250,
    val walletBalance: Int = 50_000,
    val redeemedPointsTotal: Int = 1000,
    val pointsGoalForNextTier: Int = 1923,
    val savingsDeposited: Int = 2000,
    val savingsGoal: Int = 5000,
    val topUpBalance: Int = 50,
    val selectedPaymentCategory: PaymentCategory = PaymentCategory.BILL,
    val paymentAmountText: String = "200",
    val paymentRecipientText: String = PaymentCategory.BILL.defaultRef,
    val policy: PolicyInfo = PolicyInfo(),
    val issuedChecks: List<DiscountCheckVoucher> = defaultIssuedChecks(),
    val activeCheckPreview: DiscountCheckVoucher? = null,
    val pendingCheckForPreview: DiscountCheckVoucher? = null,
    val notificationsEnabled: Boolean = true,
    val biometricEnabled: Boolean = true,
    val darkThemeEnabled: Boolean = false,
    val soundEnabled: Boolean = true,
    val transactions: List<SanadTransaction> = defaultTransactions(),
    val feedbackBanner: FeedbackMessage? = null
) {
    val pointsProgress: Float
        get() = if (safetyPoints == 1250) 0.65f
        else (safetyPoints.toFloat() / pointsGoalForNextTier.toFloat()).coerceIn(0f, 1f)

    val pointsProgressPercent: Int
        get() = (pointsProgress * 100).toInt()

    val savingsProgress: Float
        get() = if (savingsGoal <= 0) 0f
        else (savingsDeposited.toFloat() / savingsGoal.toFloat()).coerceIn(0f, 1f)

    val savingsProgressPercent: Int
        get() = (savingsProgress * 100).toInt()

    val estimatedPaymentPoints: Int
        get() {
            val amount = paymentAmountText.toIntOrNull() ?: 0
            return when {
                amount <= 0 -> 0
                amount == 200 -> 15
                else -> maxOf(5, (amount * 15) / 200)
            }
        }
}

data class FeedbackMessage(
    val title: String,
    val description: String,
    val isSuccess: Boolean = true
)

fun defaultTransactions(): List<SanadTransaction> = listOf(
    SanadTransaction(
        id = "tx_1",
        title = "سداد فاتورة إنترنت منزلي",
        subtitle = "الدفع الإلكتروني",
        amountLabel = "250 ج.م",
        pointsDelta = 20,
        timestampLabel = "اليوم، 11:30 ص",
        isPositivePoints = true
    ),
    SanadTransaction(
        id = "tx_2",
        title = "إيداع في حصالة الطوارئ",
        subtitle = "الادخار الذكي",
        amountLabel = "500 ج.م",
        pointsDelta = 10,
        timestampLabel = "أمس، 04:15 م",
        isPositivePoints = true
    ),
    SanadTransaction(
        id = "tx_3",
        title = "تفعيل تغطية المصاريف العلاجية",
        subtitle = "وثيقة #123456",
        amountLabel = "1,000 نقطة",
        pointsDelta = -1000,
        timestampLabel = "01 يناير 2026",
        isPositivePoints = false
    )
)

fun defaultIssuedChecks(): List<DiscountCheckVoucher> = listOf(
    DiscountCheckVoucher(
        checkNumber = "#CHK-123456",
        discountCode = "SND-MED-1234",
        customerName = "أنس أشرف",
        customerPhone = "01012345678",
        serviceTitle = "تغطية المصاريف العلاجية الشاملة",
        partnerCompany = "شركة سند للتأمين الصحي",
        pointsRedeemed = 1000,
        discountValue = "تغطية حتى 50,000 ج.م",
        issuedAtLabel = "2026/01/01 - 10:00 ص",
        isInsurancePolicy = true
    )
)

fun defaultInsurancePackages(): List<InsurancePackage> = listOf(
    InsurancePackage(
        id = "pkg_medical",
        title = "التأمين الصحي — تغطية المصاريف العلاجية",
        subtitle = "استخدام النقاط في وثيقة الرعاية الطبية الشاملة",
        partnerCompany = "شركة سند للتأمين الصحي",
        discountLabel = "تغطية علاجية حتى 50,000 ج.م",
        codePrefix = "MED",
        pointsCost = 1000,
        coverageLimit = "50,000 ج.م",
        durationLabel = "سنة كاملة",
        isInsurancePolicy = true,
        highlights = listOf(
            "تغطية الكشوفات الطبية والتحاليل والأشعة بنسبة 85%",
            "صرف الأدوية المزمنة والحادة من الصيدليات المعتمدة",
            "تغطية الطوارئ والإقامة بالمستشفيات داخل الشبكة"
        )
    ),
    InsurancePackage(
        id = "pkg_pharmacy",
        title = "خصم الصيدليات ومعامل التحاليل",
        subtitle = "شيك خصم فوري لدى الصيدليات والمعامل الشريكة",
        partnerCompany = "مجموعة صيدليات الشفاء ومعامل البرج",
        discountLabel = "خصم فوري 25%",
        codePrefix = "PHR",
        pointsCost = 300,
        coverageLimit = "خصم 25%",
        durationLabel = "صالح لمدة 30 يوماً",
        isInsurancePolicy = false,
        highlights = listOf(
            "خصم 25% على التحاليل الطبية والأشعة",
            "خصم 15% إلى 25% على الأدوية ومستحضرات العناية",
            "كود خصم فوري يُقدّم لموظف الكاشير"
        )
    ),
    InsurancePackage(
        id = "pkg_partner_services",
        title = "خصم المصالح والخدمات والشركات المتعاقدة",
        subtitle = "استبدال النقاط بخصم لدى الشركات ومراكز الخدمات",
        partnerCompany = "شبكة شركات ومصالح سند المعتمدة",
        discountLabel = "خصم 20% (بحد أقصى 500 ج.م)",
        codePrefix = "SRV",
        pointsCost = 400,
        coverageLimit = "خصم 20%",
        durationLabel = "صالح لمدة 30 يوماً",
        isInsurancePolicy = false,
        highlights = listOf(
            "يشمل مراكز الصيانة، الاتصالات، والخدمات الحكومية الإلكترونية",
            "يصدر شيك خصم برقم مرجعي وكود خاص باسم العميل",
            "استخدام فوري في أي فرع شريك"
        )
    ),
    InsurancePackage(
        id = "pkg_dental_vision",
        title = "باقة الأسنان والبصريات بلس",
        subtitle = "تغطية وخصم إضافي لعيادات الأسنان والنظارات الطبية",
        partnerCompany = "مراكز نور لطب الأسنان والبصريات",
        discountLabel = "تغطية 80% حتى 75,000 ج.م",
        codePrefix = "DNT",
        pointsCost = 1500,
        coverageLimit = "75,000 ج.م",
        durationLabel = "سنة كاملة",
        isInsurancePolicy = true,
        highlights = listOf(
            "جلسات علاج الأسنان والتركيبات بنسبة تغطية 80%",
            "فحص النظر السنوي وتكلفة العدسات الطبية",
            "أولوية الحجز لدى المراكز التخصصية"
        )
    )
)
