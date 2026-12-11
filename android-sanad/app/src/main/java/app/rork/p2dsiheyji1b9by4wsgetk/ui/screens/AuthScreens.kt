package app.rork.p2dsiheyji1b9by4wsgetk.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.p2dsiheyji1b9by4wsgetk.data.jsonOf
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.isAr
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.t
import app.rork.p2dsiheyji1b9by4wsgetk.ui.AppVM
import app.rork.p2dsiheyji1b9by4wsgetk.ui.Screen
import app.rork.p2dsiheyji1b9by4wsgetk.ui.components.*
import app.rork.p2dsiheyji1b9by4wsgetk.ui.theme.Sanad

@Composable
fun WelcomeScreen(vm: AppVM) {
    Column(
        Modifier.fillMaxSize().background(Sanad.Canvas).statusBarsPadding().navigationBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Segmented(
            listOf("ar" to "العربية", "en" to "English"), vm.lang, { vm.setLanguage(it) },
            modifier = Modifier.width(220.dp),
        )
        Spacer(Modifier.weight(1f))
        SanadLogo(112.dp)
        Spacer(Modifier.height(24.dp))
        Text(t("app_name"), fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Sanad.Text)
        Spacer(Modifier.height(8.dp))
        Text(t("tagline"), style = MaterialTheme.typography.bodyLarge, color = Sanad.Secondary, textAlign = TextAlign.Center)
        Spacer(Modifier.weight(1.2f))
        PrimaryButton(t("sign_up"), { vm.push(Screen.EmailAuth(true)) })
        Spacer(Modifier.height(10.dp))
        SecondaryButton(t("sign_in"), { vm.push(Screen.EmailAuth(false)) })
        Spacer(Modifier.height(16.dp))
        Text(t("prototype_note"), style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary, textAlign = TextAlign.Center)
    }
}

@Composable
fun EmailAuthScreen(vm: AppVM, startSignUp: Boolean) {
    var signUp by remember { mutableStateOf(startSignUp) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var passErr by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    val act = rememberAction()
    val invalidEmail = t("invalid_email")
    val weak = t("weak_password")
    val resetSent = t("reset_sent")

    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar("", onBack = { vm.pop() })
        Scroll {
            SanadLogo(56.dp)
            Spacer(Modifier.height(16.dp))
            Text(if (signUp) t("sign_up") else t("sign_in"), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            Field(t("email"), email, { email = it.trim(); emailErr = null }, kb = Kb.Email, hint = "name@example.com", error = emailErr)
            Field(t("password"), password, { password = it; passErr = null }, kb = Kb.Password, hint = if (signUp) t("password_hint") else null, error = passErr)
            if (!signUp) {
                TextButton(onClick = {
                    if (!validEmail(email)) { emailErr = invalidEmail; return@TextButton }
                    act.run(onDone = { info = resetSent }) { vm.api.recover(email.trim()) }
                }) { Text(t("forgot_password"), color = Sanad.Blue) }
            }
            act.error?.let { Banner(it, "error", Modifier.padding(vertical = 8.dp)) }
            info?.let { Banner(it, "ok", Modifier.padding(vertical = 8.dp)) }
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                if (signUp) t("sign_up") else t("sign_in"),
                onClick = {
                    info = null
                    var ok = true
                    if (!validEmail(email)) { emailErr = invalidEmail; ok = false }
                    if (password.length < 8) { passErr = weak; ok = false }
                    if (!ok) return@PrimaryButton
                    act.run(onDone = { vm.afterSignIn() }) {
                        if (signUp) {
                            val s = vm.api.signUp(email.trim(), password)
                            if (s == null) vm.api.signIn(email.trim(), password)
                        } else vm.api.signIn(email.trim(), password)
                    }
                },
                loading = act.busy,
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { signUp = !signUp; act.error = null; info = null }, modifier = Modifier.fillMaxWidth()) {
                Text(if (signUp) t("have_account") else t("no_account"), color = Sanad.Blue)
            }
            Text(t("terms_note"), style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

// ------------------------------------------------------------------ registration

@Composable
fun RegistrationScreen(vm: AppVM) {
    val p = vm.profile
    var step by remember { mutableIntStateOf((p?.registration_step ?: 0).coerceIn(0, 3)) }
    var name by remember { mutableStateOf(p?.full_name ?: "") }
    var nationality by remember { mutableStateOf(p?.nationality ?: "SD") }
    var dob by remember { mutableStateOf(p?.date_of_birth ?: "") }
    var phoneCode by remember { mutableStateOf(p?.phone_code ?: "") }
    var phone by remember { mutableStateOf(p?.phone ?: "") }
    var residence by remember { mutableStateOf(p?.residence_country) }
    val id = vm.identity
    var docType by remember { mutableStateOf(id?.doc_type ?: "passport") }
    var docNumber by remember { mutableStateOf(id?.doc_number ?: "") }
    var issuing by remember { mutableStateOf(id?.issuing_country ?: "SD") }
    var expiry by remember { mutableStateOf(id?.expiry_date ?: "") }
    var lang by remember { mutableStateOf(p?.preferred_language ?: vm.lang) }
    var sheet by remember { mutableStateOf<String?>(null) }
    var errors by remember { mutableStateOf(mapOf<String, String>()) }
    val act = rememberAction()

    val eName = t("invalid_name"); val eDate = t("invalid_date"); val ePhone = t("invalid_phone"); val eSel = t("select_country")
    if (phoneCode.isBlank() && residence != null) phoneCode = vm.countries.firstOrNull { it.code == residence }?.dial_code ?: ""

    fun save(nextStep: Int, body: Map<String, Any?>, after: suspend () -> Unit = {}) {
        val uid = vm.uid ?: return
        act.run(onDone = { if (nextStep >= 4) vm.afterSignIn() else step = nextStep }) {
            after()
            vm.repo.updateProfile(uid, jsonOf(*(body + ("registration_step" to maxOf(nextStep, vm.profile?.registration_step ?: 0))).toList().toTypedArray()))
            vm.refreshProfile()
        }
    }

    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("reg_title"), onBack = if (step > 0) ({ step-- }) else null) {
            TextButton(onClick = { vm.signOut() }) { Text(t("sign_out"), color = Sanad.Secondary) }
        }
        LinearProgressIndicator(
            progress = { (step + 1) / 4f }, color = Sanad.Blue, trackColor = Sanad.Line,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
        )
        Scroll {
            Spacer(Modifier.height(16.dp))
            Text(t("step_of").replace("%1", "${step + 1}"), style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary)
            Text(
                when (step) { 0 -> t("reg_personal"); 1 -> t("reg_contact"); 2 -> t("reg_identity"); else -> t("reg_confirm") },
                style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 12.dp),
            )
            when (step) {
                0 -> {
                    Field(t("full_name"), name, { name = it; errors = errors - "name" }, hint = t("full_name_hint"), error = errors["name"])
                    SelectField(t("nationality"), countryName(vm.countries, nationality), { sheet = "nat" })
                    Field(t("dob"), dob, { dob = it; errors = errors - "dob" }, hint = t("date_format"), error = errors["dob"])
                    act.error?.let { Banner(it, "error", Modifier.padding(vertical = 8.dp)) }
                    Spacer(Modifier.height(16.dp))
                    PrimaryButton(t("continue"), {
                        val e = mutableMapOf<String, String>()
                        if (name.trim().split(Regex("\\s+")).size < 2) e["name"] = eName
                        if (!validDate(dob)) e["dob"] = eDate
                        errors = e
                        if (e.isEmpty()) save(1, mapOf("full_name" to name.trim(), "nationality" to nationality, "date_of_birth" to latin(dob.trim())))
                    }, loading = act.busy)
                }
                1 -> {
                    SelectField(t("residence"), residence?.let { countryName(vm.countries, it) }, { sheet = "res" }, error = errors["res"])
                    Row(verticalAlignment = Alignment.Bottom) {
                        SelectField(t("dial_code"), phoneCode.ifBlank { null }, { sheet = "dial" }, modifier = Modifier.width(120.dp))
                        Spacer(Modifier.width(8.dp))
                        Field(t("phone"), phone, { phone = latin(it); errors = errors - "phone" }, kb = Kb.Phone, error = errors["phone"], modifier = Modifier.weight(1f))
                    }
                    Field(t("email"), vm.profile?.email ?: vm.api.session?.email ?: "", {}, enabled = false)
                    act.error?.let { Banner(it, "error", Modifier.padding(vertical = 8.dp)) }
                    Spacer(Modifier.height(16.dp))
                    PrimaryButton(t("continue"), {
                        val e = mutableMapOf<String, String>()
                        if (residence == null) e["res"] = eSel
                        val d = digitsOnly(phone).trimStart('0')
                        if (d.length !in 6..14 || phoneCode.isBlank()) e["phone"] = ePhone
                        errors = e
                        if (e.isEmpty()) save(2, mapOf("residence_country" to residence, "phone_code" to phoneCode, "phone" to d))
                    }, loading = act.busy)
                }
                2 -> {
                    Banner(t("identity_note"))
                    Spacer(Modifier.height(8.dp))
                    Segmented(
                        listOf("passport" to t("passport"), "national_id" to t("national_id"), "residence_permit" to t("residence_permit")),
                        docType, { docType = it },
                    )
                    Field(t("doc_number"), docNumber, { docNumber = it.trim(); errors = errors - "doc" }, error = errors["doc"])
                    SelectField(t("issuing_country"), countryName(vm.countries, issuing), { sheet = "iss" })
                    Field(t("expiry") + " (" + t("optional") + ")", expiry, { expiry = it; errors = errors - "exp" }, hint = t("date_format"), error = errors["exp"])
                    act.error?.let { Banner(it, "error", Modifier.padding(vertical = 8.dp)) }
                    Spacer(Modifier.height(16.dp))
                    PrimaryButton(t("continue"), {
                        val e = mutableMapOf<String, String>()
                        if (docNumber.isBlank()) { save(3, emptyMap()); return@PrimaryButton }
                        if (docNumber.length < 4) e["doc"] = t_required(vm.lang)
                        if (expiry.isNotBlank() && !validDate(expiry)) e["exp"] = eDate
                        errors = e
                        if (e.isEmpty()) {
                            val uid = vm.uid ?: return@PrimaryButton
                            save(3, emptyMap()) {
                                vm.repo.saveIdentity(jsonOf(
                                    "user_id" to uid, "doc_type" to docType, "doc_number" to latin(docNumber),
                                    "issuing_country" to issuing, "expiry_date" to expiry.trim().ifBlank { null }?.let { latin(it) },
                                ))
                            }
                        }
                    }, loading = act.busy)
                    TextButton(onClick = { save(3, emptyMap()) }, modifier = Modifier.fillMaxWidth()) { Text(t("skip"), color = Sanad.Blue) }
                }
                else -> {
                    SectionLabel(t("preferred_language"))
                    Segmented(listOf("ar" to "العربية", "en" to "English"), lang, { lang = it; vm.setLanguage(it) })
                    Spacer(Modifier.height(16.dp))
                    SectionLabel(t("review_details"))
                    Card {
                        KeyValue(t("full_name"), name)
                        KeyValue(t("nationality"), countryName(vm.countries, nationality) ?: "—")
                        KeyValue(t("dob"), dob)
                        KeyValue(t("residence"), countryName(vm.countries, residence) ?: "—")
                        KeyValue(t("phone"), "$phoneCode $phone")
                        KeyValue(t("documents"), if (docNumber.isBlank()) t("v_not_submitted") else t(docType) + " •••" + docNumber.takeLast(3))
                    }
                    Spacer(Modifier.height(12.dp))
                    Banner(t("prototype_note"))
                    act.error?.let { Banner(it, "error", Modifier.padding(vertical = 8.dp)) }
                    Spacer(Modifier.height(16.dp))
                    PrimaryButton(t("finish"), { save(4, mapOf("preferred_language" to lang)) }, loading = act.busy)
                }
            }
        }
    }

    when (sheet) {
        "nat" -> CountrySheet(vm.countries, t("nationality"), nationality, onPick = { nationality = it.code }, onDismiss = { sheet = null })
        "res" -> CountrySheet(vm.countries, t("residence"), residence, onPick = {
            residence = it.code; phoneCode = it.dial_code; errors = errors - "res"
        }, onDismiss = { sheet = null })
        "dial" -> CountrySheet(vm.countries, t("dial_code"), null, showDial = true, onPick = { phoneCode = it.dial_code }, onDismiss = { sheet = null })
        "iss" -> CountrySheet(vm.countries, t("issuing_country"), issuing, onPick = { issuing = it.code }, onDismiss = { sheet = null })
    }
}

private fun t_required(lang: String) = if (lang == "ar") "أدخل رقمًا صحيحًا" else "Enter a valid number"
