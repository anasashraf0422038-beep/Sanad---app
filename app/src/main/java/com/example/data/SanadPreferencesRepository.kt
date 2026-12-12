package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DiscountCheckVoucher
import com.example.model.SanadTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.sanadDataStore: DataStore<Preferences> by preferencesDataStore(name = "sanad_prefs")

data class PersistedSanadData(
    val userName: String = "أنس أشرف",
    val userPhone: String = "01012345678",
    val registeredPassword: String = "123456",
    val hasRegisteredCredentials: Boolean = false,
    val safetyPoints: Int = 1250,
    val walletBalance: Int = 50_000,
    val redeemedPointsTotal: Int = 1000,
    val savingsDeposited: Int = 2000,
    val savingsGoal: Int = 5000,
    val topUpBalance: Int = 50,
    val policyNumber: String = "#123456",
    val policyCoverage: String = "تغطية المصاريف العلاجية الشاملة",
    val policyLimit: String = "50,000 ج.م",
    val policyActive: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val biometricEnabled: Boolean = true,
    val darkThemeEnabled: Boolean = false,
    val soundEnabled: Boolean = true,
    val transactions: List<SanadTransaction>? = null,
    val issuedChecks: List<DiscountCheckVoucher>? = null
)

class SanadPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val REGISTERED_PASSWORD = stringPreferencesKey("registered_password")
        val HAS_REGISTERED = booleanPreferencesKey("has_registered")
        val SAFETY_POINTS = intPreferencesKey("safety_points")
        val WALLET_BALANCE = intPreferencesKey("wallet_balance")
        val REDEEMED_POINTS_TOTAL = intPreferencesKey("redeemed_points_total")
        val SAVINGS_DEPOSITED = intPreferencesKey("savings_deposited")
        val SAVINGS_GOAL = intPreferencesKey("savings_goal")
        val TOP_UP_BALANCE = intPreferencesKey("top_up_balance")
        val POLICY_NUMBER = stringPreferencesKey("policy_number")
        val POLICY_COVERAGE = stringPreferencesKey("policy_coverage")
        val POLICY_LIMIT = stringPreferencesKey("policy_limit")
        val POLICY_ACTIVE = booleanPreferencesKey("policy_active")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val DARK_THEME_ENABLED = booleanPreferencesKey("dark_theme_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val TRANSACTIONS_JSON = stringPreferencesKey("transactions_json")
        val ISSUED_CHECKS_JSON = stringPreferencesKey("issued_checks_json")
    }

    val dataFlow: Flow<PersistedSanadData> = context.sanadDataStore.data.map { prefs ->
        PersistedSanadData(
            userName = prefs[Keys.USER_NAME] ?: "أنس أشرف",
            userPhone = prefs[Keys.USER_PHONE] ?: "01012345678",
            registeredPassword = prefs[Keys.REGISTERED_PASSWORD] ?: "123456",
            hasRegisteredCredentials = prefs[Keys.HAS_REGISTERED] ?: false,
            safetyPoints = prefs[Keys.SAFETY_POINTS] ?: 1250,
            walletBalance = prefs[Keys.WALLET_BALANCE] ?: 50_000,
            redeemedPointsTotal = prefs[Keys.REDEEMED_POINTS_TOTAL] ?: 1000,
            savingsDeposited = prefs[Keys.SAVINGS_DEPOSITED] ?: 2000,
            savingsGoal = prefs[Keys.SAVINGS_GOAL] ?: 5000,
            topUpBalance = prefs[Keys.TOP_UP_BALANCE] ?: 50,
            policyNumber = prefs[Keys.POLICY_NUMBER] ?: "#123456",
            policyCoverage = prefs[Keys.POLICY_COVERAGE] ?: "تغطية المصاريف العلاجية الشاملة",
            policyLimit = prefs[Keys.POLICY_LIMIT] ?: "50,000 ج.م",
            policyActive = prefs[Keys.POLICY_ACTIVE] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: true,
            darkThemeEnabled = prefs[Keys.DARK_THEME_ENABLED] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            transactions = prefs[Keys.TRANSACTIONS_JSON]?.let(::decodeTransactions),
            issuedChecks = prefs[Keys.ISSUED_CHECKS_JSON]?.let(::decodeChecks)
        )
    }

    suspend fun updatePoints(points: Int, redeemedTotal: Int? = null) {
        context.sanadDataStore.edit {
            it[Keys.SAFETY_POINTS] = points.coerceAtLeast(0)
            if (redeemedTotal != null) {
                it[Keys.REDEEMED_POINTS_TOTAL] = redeemedTotal.coerceAtLeast(0)
            }
        }
    }

    suspend fun updateSavings(deposited: Int, goal: Int) {
        context.sanadDataStore.edit {
            it[Keys.SAVINGS_DEPOSITED] = deposited.coerceAtLeast(0)
            it[Keys.SAVINGS_GOAL] = goal.coerceAtLeast(500)
        }
    }

    suspend fun updateTopUpBalance(balance: Int) {
        context.sanadDataStore.edit { it[Keys.TOP_UP_BALANCE] = balance.coerceAtLeast(0) }
    }

    suspend fun updateWalletBalance(balance: Int) {
        context.sanadDataStore.edit { it[Keys.WALLET_BALANCE] = balance.coerceAtLeast(0) }
    }

    suspend fun updateTransactions(transactions: List<SanadTransaction>) {
        context.sanadDataStore.edit {
            it[Keys.TRANSACTIONS_JSON] = encodeTransactions(transactions.take(50))
        }
    }

    suspend fun updateIssuedChecks(checks: List<DiscountCheckVoucher>) {
        context.sanadDataStore.edit {
            it[Keys.ISSUED_CHECKS_JSON] = encodeChecks(checks.take(30))
        }
    }

    suspend fun updatePolicy(number: String, coverage: String, limit: String, active: Boolean) {
        context.sanadDataStore.edit {
            it[Keys.POLICY_NUMBER] = number
            it[Keys.POLICY_COVERAGE] = coverage
            it[Keys.POLICY_LIMIT] = limit
            it[Keys.POLICY_ACTIVE] = active
        }
    }

    suspend fun updateProfile(
        name: String,
        phone: String,
        password: String? = null,
        markRegistered: Boolean = false
    ) {
        context.sanadDataStore.edit {
            it[Keys.USER_NAME] = name
            it[Keys.USER_PHONE] = phone
            if (password != null) {
                it[Keys.REGISTERED_PASSWORD] = password
            }
            if (markRegistered) {
                it[Keys.HAS_REGISTERED] = true
            }
        }
    }

    suspend fun updatePreferences(
        notifications: Boolean,
        biometric: Boolean,
        darkTheme: Boolean,
        sound: Boolean
    ) {
        context.sanadDataStore.edit {
            it[Keys.NOTIFICATIONS_ENABLED] = notifications
            it[Keys.BIOMETRIC_ENABLED] = biometric
            it[Keys.DARK_THEME_ENABLED] = darkTheme
            it[Keys.SOUND_ENABLED] = sound
        }
    }

    suspend fun resetDemoData() {
        context.sanadDataStore.edit { it.clear() }
    }
}

internal fun encodeTransactions(transactions: List<SanadTransaction>): String {
    val array = JSONArray()
    transactions.forEach { tx ->
        val obj = JSONObject().apply {
            put("id", tx.id)
            put("title", tx.title)
            put("subtitle", tx.subtitle)
            put("amountLabel", tx.amountLabel)
            put("pointsDelta", tx.pointsDelta)
            put("timestampLabel", tx.timestampLabel)
            put("isPositivePoints", tx.isPositivePoints)
        }
        array.put(obj)
    }
    return array.toString()
}

internal fun decodeTransactions(raw: String): List<SanadTransaction>? {
    return try {
        val array = JSONArray(raw)
        buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    SanadTransaction(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        subtitle = obj.getString("subtitle"),
                        amountLabel = obj.getString("amountLabel"),
                        pointsDelta = obj.getInt("pointsDelta"),
                        timestampLabel = obj.getString("timestampLabel"),
                        isPositivePoints = obj.optBoolean("isPositivePoints", true)
                    )
                )
            }
        }
    } catch (_: Exception) {
        null
    }
}

internal fun encodeChecks(checks: List<DiscountCheckVoucher>): String {
    val array = JSONArray()
    checks.forEach { check ->
        val obj = JSONObject().apply {
            put("checkNumber", check.checkNumber)
            put("discountCode", check.discountCode)
            put("customerName", check.customerName)
            put("customerPhone", check.customerPhone)
            put("serviceTitle", check.serviceTitle)
            put("partnerCompany", check.partnerCompany)
            put("pointsRedeemed", check.pointsRedeemed)
            put("discountValue", check.discountValue)
            put("issuedAtLabel", check.issuedAtLabel)
            put("isInsurancePolicy", check.isInsurancePolicy)
        }
        array.put(obj)
    }
    return array.toString()
}

internal fun decodeChecks(raw: String): List<DiscountCheckVoucher>? {
    return try {
        val array = JSONArray(raw)
        buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    DiscountCheckVoucher(
                        checkNumber = obj.getString("checkNumber"),
                        discountCode = obj.getString("discountCode"),
                        customerName = obj.getString("customerName"),
                        customerPhone = obj.getString("customerPhone"),
                        serviceTitle = obj.getString("serviceTitle"),
                        partnerCompany = obj.getString("partnerCompany"),
                        pointsRedeemed = obj.getInt("pointsRedeemed"),
                        discountValue = obj.getString("discountValue"),
                        issuedAtLabel = obj.getString("issuedAtLabel"),
                        isInsurancePolicy = obj.optBoolean("isInsurancePolicy", false)
                    )
                )
            }
        }
    } catch (_: Exception) {
        null
    }
}

