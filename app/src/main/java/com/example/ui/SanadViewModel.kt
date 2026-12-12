package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SanadPreferencesRepository
import com.example.model.DiscountCheckVoucher
import com.example.model.FeedbackMessage
import com.example.model.InsurancePackage
import com.example.model.PaymentCategory
import com.example.model.SanadTransaction
import com.example.model.SanadUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class SanadViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SanadPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(SanadUiState())
    val uiState: StateFlow<SanadUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.dataFlow.collect { saved ->
                _uiState.update { current ->
                    current.copy(
                        userName = saved.userName,
                        userPhone = saved.userPhone,
                        registeredPassword = saved.registeredPassword,
                        hasRegisteredCredentials = saved.hasRegisteredCredentials,
                        safetyPoints = saved.safetyPoints,
                        walletBalance = saved.walletBalance,
                        redeemedPointsTotal = saved.redeemedPointsTotal,
                        savingsDeposited = saved.savingsDeposited,
                        savingsGoal = saved.savingsGoal,
                        topUpBalance = saved.topUpBalance,
                        policy = current.policy.copy(
                            policyNumber = saved.policyNumber,
                            coverageTitle = saved.policyCoverage,
                            coverageLimit = saved.policyLimit,
                            isActive = saved.policyActive,
                            holderName = saved.userName
                        ),
                        notificationsEnabled = saved.notificationsEnabled,
                        biometricEnabled = saved.biometricEnabled,
                        darkThemeEnabled = saved.darkThemeEnabled,
                        soundEnabled = saved.soundEnabled,
                        transactions = saved.transactions ?: current.transactions,
                        issuedChecks = saved.issuedChecks ?: current.issuedChecks
                    )
                }
            }
        }
    }

    fun login(phone: String, password: String): Boolean {
        val cleanPhone = phone.trim()
        if (cleanPhone.length < 8 || password.length < 4) {
            _uiState.update {
                it.copy(
                    feedbackBanner = FeedbackMessage(
                        title = "تحقق من البيانات",
                        description = "يرجى إدخال رقم هاتف صحيح وكلمة مرور لا تقل عن 4 أحرف.",
                        isSuccess = false
                    )
                )
            }
            return false
        }

        val current = _uiState.value
        if (current.hasRegisteredCredentials &&
            cleanPhone == current.userPhone &&
            password != current.registeredPassword
        ) {
            _uiState.update {
                it.copy(
                    feedbackBanner = FeedbackMessage(
                        title = "كلمة المرور غير صحيحة",
                        description = "يرجى إدخال كلمة المرور التي سجلت بها أول مرة لهذا الرقم.",
                        isSuccess = false
                    )
                )
            }
            return false
        }

        val shouldSaveCredentials = !current.hasRegisteredCredentials || cleanPhone != current.userPhone
        if (shouldSaveCredentials) {
            viewModelScope.launch {
                repository.updateProfile(
                    name = current.userName,
                    phone = cleanPhone,
                    password = password,
                    markRegistered = true
                )
            }
        }

        _uiState.update {
            it.copy(
                isLoggedIn = true,
                userPhone = cleanPhone,
                registeredPassword = if (shouldSaveCredentials) password else it.registeredPassword,
                hasRegisteredCredentials = true,
                feedbackBanner = null
            )
        }
        return true
    }

    fun verifyPaymentCredentials(phone: String, password: String): Boolean {
        val current = _uiState.value
        return phone.trim() == current.userPhone.trim() && password == current.registeredPassword
    }

    fun logout() {
        _uiState.update {
            it.copy(
                isLoggedIn = false,
                feedbackBanner = null
            )
        }
    }

    fun selectPaymentCategory(category: PaymentCategory) {
        _uiState.update {
            it.copy(
                selectedPaymentCategory = category,
                paymentRecipientText = category.defaultRef
            )
        }
    }

    fun updatePaymentAmount(amount: String) {
        val filtered = amount.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(paymentAmountText = filtered) }
    }

    fun updatePaymentRecipient(recipient: String) {
        _uiState.update { it.copy(paymentRecipientText = recipient) }
    }

    fun confirmPayment(): FeedbackMessage? {
        val current = _uiState.value
        val amount = current.paymentAmountText.toIntOrNull() ?: 0
        if (amount <= 0) {
            val error = FeedbackMessage(
                title = "مبلغ غير صالح",
                description = "يرجى إدخال مبلغ دفع أكبر من صفر.",
                isSuccess = false
            )
            _uiState.update { it.copy(feedbackBanner = error) }
            return null
        }

        if (amount > current.walletBalance) {
            val error = FeedbackMessage(
                title = "الرصيد غير كافٍ",
                description = "المبلغ المطلوب (${formatNumber(amount)} ج.م) أكبر من المبلغ المتاح معك (${formatNumber(current.walletBalance)} ج.م).",
                isSuccess = false
            )
            _uiState.update { it.copy(feedbackBanner = error) }
            return null
        }

        val recipientLabel = current.paymentRecipientText.ifBlank { "المستفيد" }
        val earnedPoints = current.estimatedPaymentPoints
        val newTotalPoints = current.safetyPoints + earnedPoints
        val newWalletBalance = (current.walletBalance - amount).coerceAtLeast(0)
        val isTopUp = current.selectedPaymentCategory == PaymentCategory.TOP_UP
        val newTopUpBalance = if (isTopUp) current.topUpBalance + amount else current.topUpBalance

        val newTx = SanadTransaction(
            id = "tx_${System.currentTimeMillis()}",
            title = "${current.selectedPaymentCategory.titleAr} - $recipientLabel",
            subtitle = if (isTopUp) "تم شحن الرصيد" else "تم تحويل مبلغ مالي",
            amountLabel = "-${formatNumber(amount)} ج.م",
            pointsDelta = earnedPoints,
            timestampLabel = "الآن",
            isPositivePoints = true
        )

        val success = if (isTopUp) {
            FeedbackMessage(
                title = "تم شحن الرصيد بنجاح",
                description = "تم شحن رصيد بمبلغ ${formatNumber(amount)} ج.م الآن رصيدك ${formatNumber(newTopUpBalance)} ج.م، وتبقى معك ${formatNumber(newWalletBalance)} ج.م، وأُضيفت +$earnedPoints نقطة أمان.",
                isSuccess = true
            )
        } else {
            FeedbackMessage(
                title = "تم التحويل بنجاح",
                description = "تم تحويل مبلغ مالي (${formatNumber(amount)} ج.م) إلى رقم $recipientLabel بنجاح، وتبقى معك ${formatNumber(newWalletBalance)} ج.م، وأُضيفت +$earnedPoints نقطة أمان إلى رصيدك.",
                isSuccess = true
            )
        }

        val updatedTransactions = listOf(newTx) + current.transactions

        viewModelScope.launch {
            repository.updatePoints(newTotalPoints)
            repository.updateWalletBalance(newWalletBalance)
            repository.updateTransactions(updatedTransactions)
            if (isTopUp) {
                repository.updateTopUpBalance(newTopUpBalance)
            }
        }

        _uiState.update {
            it.copy(
                safetyPoints = newTotalPoints,
                walletBalance = newWalletBalance,
                topUpBalance = newTopUpBalance,
                transactions = updatedTransactions,
                feedbackBanner = success
            )
        }
        return success
    }

    fun depositToSavings(amount: Int): FeedbackMessage? {
        if (amount <= 0) return null
        val current = _uiState.value
        if (amount > current.walletBalance) {
            val error = FeedbackMessage(
                title = "الرصيد غير كافٍ",
                description = "مبلغ الإيداع (${formatNumber(amount)} ج.م) أكبر من المبلغ المتاح معك (${formatNumber(current.walletBalance)} ج.م).",
                isSuccess = false
            )
            _uiState.update { it.copy(feedbackBanner = error) }
            return null
        }

        val newDeposited = current.savingsDeposited + amount
        val newWalletBalance = (current.walletBalance - amount).coerceAtLeast(0)
        val bonusPoints = maxOf(5, amount / 50)
        val newPoints = current.safetyPoints + bonusPoints

        val newTx = SanadTransaction(
            id = "tx_${System.currentTimeMillis()}",
            title = "إيداع في حصالة الادخار",
            subtitle = "صندوق الطوارئ والعائلة",
            amountLabel = "-${formatNumber(amount)} ج.م",
            pointsDelta = bonusPoints,
            timestampLabel = "الآن",
            isPositivePoints = true
        )

        val success = FeedbackMessage(
            title = "تم الإيداع بنجاح!",
            description = "أُضيف ${formatNumber(amount)} ج.م إلى حصالتك، وتبقى معك ${formatNumber(newWalletBalance)} ج.م، وحصلت على +$bonusPoints نقطة أمان.",
            isSuccess = true
        )

        val updatedTransactions = listOf(newTx) + current.transactions

        viewModelScope.launch {
            repository.updateSavings(newDeposited, current.savingsGoal)
            repository.updatePoints(newPoints)
            repository.updateWalletBalance(newWalletBalance)
            repository.updateTransactions(updatedTransactions)
        }

        _uiState.update {
            it.copy(
                savingsDeposited = newDeposited,
                walletBalance = newWalletBalance,
                safetyPoints = newPoints,
                transactions = updatedTransactions,
                feedbackBanner = success
            )
        }
        return success
    }

    fun updateSavingsGoal(newGoal: Int) {
        if (newGoal < 500) return
        val current = _uiState.value
        viewModelScope.launch {
            repository.updateSavings(current.savingsDeposited, newGoal)
        }
        _uiState.update {
            it.copy(
                savingsGoal = newGoal,
                feedbackBanner = FeedbackMessage(
                    title = "تم تحديث الهدف",
                    description = "أصبح هدف الادخار الجديد ${formatNumber(newGoal)} ج.م.",
                    isSuccess = true
                )
            )
        }
    }

    fun redeemInsurancePackage(pkg: InsurancePackage): Boolean {
        val current = _uiState.value
        if (current.safetyPoints < pkg.pointsCost) {
            _uiState.update {
                it.copy(
                    feedbackBanner = FeedbackMessage(
                        title = "رصيد النقاط غير كافٍ",
                        description = "تحتاج إلى ${formatNumber(pkg.pointsCost)} نقطة أمان للاستفادة من ${pkg.title}.",
                        isSuccess = false
                    )
                )
            }
            return false
        }

        val remainingPoints = current.safetyPoints - pkg.pointsCost
        val newRedeemedTotal = current.redeemedPointsTotal + pkg.pointsCost
        val randomDigits = Random.nextInt(1000, 9999)
        val checkNumber = "#CHK-${Random.nextInt(100000, 999999)}"
        val discountCode = "SND-${pkg.codePrefix}-$randomDigits"
        val nowFormatted = SimpleDateFormat("yyyy/MM/dd · hh:mm a", Locale("ar", "EG")).format(Date())

        val newCheck = DiscountCheckVoucher(
            checkNumber = checkNumber,
            discountCode = discountCode,
            customerName = current.userName,
            customerPhone = current.userPhone,
            serviceTitle = pkg.title,
            partnerCompany = pkg.partnerCompany,
            pointsRedeemed = pkg.pointsCost,
            discountValue = pkg.discountLabel,
            issuedAtLabel = nowFormatted,
            isInsurancePolicy = pkg.isInsurancePolicy
        )

        val policyNum = if (pkg.isInsurancePolicy) {
            if (pkg.id == "pkg_medical") "#123456" else "#123890"
        } else {
            current.policy.policyNumber
        }

        val newTx = SanadTransaction(
            id = "tx_${System.currentTimeMillis()}",
            title = "استخدام ${formatNumber(pkg.pointsCost)} نقطة - ${pkg.title}",
            subtitle = "كود الخصم: $discountCode",
            amountLabel = "${formatNumber(pkg.pointsCost)} نقطة",
            pointsDelta = -pkg.pointsCost,
            timestampLabel = nowFormatted,
            isPositivePoints = false
        )

        val updatedChecks = listOf(newCheck) + current.issuedChecks
        val updatedTransactions = listOf(newTx) + current.transactions

        viewModelScope.launch {
            repository.updatePoints(remainingPoints, newRedeemedTotal)
            repository.updateIssuedChecks(updatedChecks)
            repository.updateTransactions(updatedTransactions)
            if (pkg.isInsurancePolicy) {
                repository.updatePolicy(
                    number = policyNum,
                    coverage = pkg.title,
                    limit = pkg.coverageLimit,
                    active = true
                )
            }
        }

        _uiState.update {
            it.copy(
                safetyPoints = remainingPoints,
                redeemedPointsTotal = newRedeemedTotal,
                policy = if (pkg.isInsurancePolicy) {
                    it.policy.copy(
                        policyNumber = policyNum,
                        coverageTitle = pkg.title,
                        coverageLimit = pkg.coverageLimit,
                        isActive = true,
                        redeemedPoints = pkg.pointsCost
                    )
                } else it.policy,
                issuedChecks = updatedChecks,
                pendingCheckForPreview = newCheck,
                transactions = updatedTransactions,
                feedbackBanner = FeedbackMessage(
                    title = "تم الاستخدام بنجاح!",
                    description = "تم استبدال ${formatNumber(pkg.pointsCost)} نقطة واستخدامها في ${pkg.title} لدى ${pkg.partnerCompany}.\nاضغط على عرض شيك الخصم لإظهار الكود للشركة.",
                    isSuccess = true
                )
            )
        }
        return true
    }

    fun openPendingCheck() {
        _uiState.update {
            it.copy(
                activeCheckPreview = it.pendingCheckForPreview,
                pendingCheckForPreview = null
            )
        }
    }

    fun openCheck(check: DiscountCheckVoucher) {
        _uiState.update { it.copy(activeCheckPreview = check) }
    }

    fun dismissCheckPreview() {
        _uiState.update { it.copy(activeCheckPreview = null, pendingCheckForPreview = null) }
    }

    fun updateProfileDetails(name: String, phone: String) {
        val cleanName = name.trim().ifBlank { "أنس أشرف" }
        val cleanPhone = phone.trim().ifBlank { "01012345678" }
        viewModelScope.launch {
            repository.updateProfile(cleanName, cleanPhone)
        }
        _uiState.update {
            it.copy(
                userName = cleanName,
                userPhone = cleanPhone,
                policy = it.policy.copy(holderName = cleanName),
                feedbackBanner = FeedbackMessage(
                    title = "تم تحديث البيانات",
                    description = "تم حفظ تعديلات الملف الشخصي بنجاح.",
                    isSuccess = true
                )
            )
        }
    }

    fun togglePreferences(
        notifications: Boolean = _uiState.value.notificationsEnabled,
        biometric: Boolean = _uiState.value.biometricEnabled,
        darkTheme: Boolean = _uiState.value.darkThemeEnabled,
        sound: Boolean = _uiState.value.soundEnabled
    ) {
        viewModelScope.launch {
            repository.updatePreferences(notifications, biometric, darkTheme, sound)
        }
        _uiState.update {
            it.copy(
                notificationsEnabled = notifications,
                biometricEnabled = biometric,
                darkThemeEnabled = darkTheme,
                soundEnabled = sound
            )
        }
    }

    fun resetDemo() {
        viewModelScope.launch {
            repository.resetDemoData()
        }
        _uiState.update {
            SanadUiState(
                isLoggedIn = it.isLoggedIn,
                feedbackBanner = FeedbackMessage(
                    title = "تمت استعادة البيانات الافتراضية",
                    description = "عاد المبلغ المتاح إلى 50,000 ج.م، والنقاط إلى 1,250 نقطة، والادخار إلى 2,000 من أصل 5,000 ج.م.",
                    isSuccess = true
                )
            )
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackBanner = null) }
    }

    fun showInfoFeedback(title: String, description: String) {
        _uiState.update {
            it.copy(feedbackBanner = FeedbackMessage(title = title, description = description, isSuccess = true))
        }
    }
}

fun formatNumber(value: Int): String {
    return NumberFormat.getNumberInstance(Locale.US).format(value)
}
