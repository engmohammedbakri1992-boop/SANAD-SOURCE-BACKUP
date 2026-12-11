package app.rork.p2dsiheyji1b9by4wsgetk.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.rork.p2dsiheyji1b9by4wsgetk.data.Api
import app.rork.p2dsiheyji1b9by4wsgetk.data.AppSettings
import app.rork.p2dsiheyji1b9by4wsgetk.data.Country
import app.rork.p2dsiheyji1b9by4wsgetk.data.Currency
import app.rork.p2dsiheyji1b9by4wsgetk.data.Identity
import app.rork.p2dsiheyji1b9by4wsgetk.data.Profile
import app.rork.p2dsiheyji1b9by4wsgetk.data.Repo
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Phase { Loading, SignedOut, Registration, Ready, Failed }

sealed interface Screen {
    data class EmailAuth(val signUp: Boolean) : Screen
    data class Review(val from: String, val amount: String) : Screen
    data class Submitted(val id: String) : Screen
    data class InquiryDetail(val id: String) : Screen
    data class BeneficiaryEdit(val id: String?) : Screen
    data object ProfileEdit : Screen
    data object Privacy : Screen
    // admin
    data class AdminCustomer(val id: String) : Screen
    data class AdminInquiry(val id: String) : Screen
    data class AdminPair(val pairId: String) : Screen
    data object AdminCurrencies : Screen
    data object AdminDirectory : Screen
    data class AdminInstitution(val id: String?) : Screen
    data object AdminCountries : Screen
    data object AdminSettings : Screen
    data object AdminAdmins : Screen
    data object AdminAudit : Screen
}

class AppVM(app: Application) : AndroidViewModel(app) {
    val api = Api(app)
    val repo = Repo(api)
    private val prefs = app.getSharedPreferences("sanad_prefs", Context.MODE_PRIVATE)

    var lang by mutableStateOf(prefs.getString("lang", "ar") ?: "ar")
        private set
    var phase by mutableStateOf(Phase.Loading)
    var profile by mutableStateOf<Profile?>(null)
    var identity by mutableStateOf<Identity?>(null)
    var role by mutableStateOf<String?>(null)
    var adminMode by mutableStateOf(false)
    var settings by mutableStateOf(AppSettings())
    var countries by mutableStateOf<List<Country>>(emptyList())
    var currencies by mutableStateOf<List<Currency>>(emptyList())
    var tab by mutableIntStateOf(0)
    val stack = mutableStateListOf<Screen>()

    // calculator state survives tab switches
    var calcFrom by mutableStateOf<String?>(null)
    var calcAmount by mutableStateOf("100")
    var dataVersion by mutableIntStateOf(0)

    val uid: String? get() = api.session?.userId
    val isAdmin: Boolean get() = role != null

    init { bootstrap() }

    fun setLanguage(l: String) {
        lang = l
        prefs.edit().putString("lang", l).apply()
    }

    fun push(s: Screen) { stack.add(s) }
    fun pop() { if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex) }
    fun popTo(s: Screen?) { stack.clear(); if (s != null) stack.add(s) }
    fun bump() { dataVersion++ }

    fun bootstrap() {
        phase = Phase.Loading
        viewModelScope.launch {
            try {
                if (!api.isConfigured) { phase = Phase.Failed; return@launch }
                if (api.session == null) {
                    runCatching { countries = repo.countries() }
                    phase = Phase.SignedOut
                    return@launch
                }
                loadAll()
            } catch (e: Throwable) {
                if (api.session == null) phase = Phase.SignedOut else phase = Phase.Failed
            }
        }
    }

    private suspend fun loadAll() {
        val id = uid ?: run { phase = Phase.SignedOut; return }
        val s = viewModelScope.async { repo.settings() }
        val c = viewModelScope.async { repo.countries() }
        val cu = viewModelScope.async { repo.currencies() }
        val r = viewModelScope.async { repo.adminRole(id) }
        var p = repo.myProfile(id)
        if (p == null) { delay(800); p = repo.myProfile(id) }
        settings = s.await(); countries = c.await(); currencies = cu.await(); role = r.await()
        profile = p
        identity = runCatching { repo.myIdentity(id) }.getOrNull()
        if (calcFrom == null) {
            val residenceCurrency = countries.firstOrNull { it.code == p?.residence_country }?.currency_code
            calcFrom = currencies.firstOrNull { it.code == residenceCurrency && it.code != "SDG" && it.enabled }?.code
                ?: currencies.firstOrNull { it.code == "USD" && it.enabled }?.code
                ?: currencies.firstOrNull { it.code != "SDG" && it.enabled }?.code
        }
        if (role != null && phase != Phase.Ready) adminMode = true
        phase = if (role == null && (p == null || p.registration_step < 4)) Phase.Registration else Phase.Ready
    }

    suspend fun refreshProfile() {
        val id = uid ?: return
        profile = repo.myProfile(id)
        identity = runCatching { repo.myIdentity(id) }.getOrNull()
    }

    fun reloadReference() {
        viewModelScope.launch {
            runCatching { currencies = repo.currencies() }
            runCatching { countries = repo.countries() }
            runCatching { settings = repo.settings() }
        }
    }

    fun afterSignIn() {
        stack.clear(); tab = 0
        phase = Phase.Loading
        viewModelScope.launch {
            try { loadAll() } catch (e: Throwable) { phase = Phase.Failed }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            api.signOut()
            profile = null; identity = null; role = null; adminMode = false
            stack.clear(); tab = 0; calcFrom = null
            phase = Phase.SignedOut
        }
    }

    fun localSignedOut() {
        api.clearSession()
        profile = null; identity = null; role = null; adminMode = false
        stack.clear(); tab = 0; calcFrom = null
        phase = Phase.SignedOut
    }
}
