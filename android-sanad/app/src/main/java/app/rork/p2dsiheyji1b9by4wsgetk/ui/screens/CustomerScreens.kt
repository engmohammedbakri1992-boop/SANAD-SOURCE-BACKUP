package app.rork.p2dsiheyji1b9by4wsgetk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.p2dsiheyji1b9by4wsgetk.data.Beneficiary
import app.rork.p2dsiheyji1b9by4wsgetk.data.Inquiry
import app.rork.p2dsiheyji1b9by4wsgetk.data.InstField
import app.rork.p2dsiheyji1b9by4wsgetk.data.Institution
import app.rork.p2dsiheyji1b9by4wsgetk.data.Quote
import app.rork.p2dsiheyji1b9by4wsgetk.data.StatusEvent
import app.rork.p2dsiheyji1b9by4wsgetk.data.jsonOf
import app.rork.p2dsiheyji1b9by4wsgetk.data.str
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.LocalLang
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.isAr
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.loc
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.t
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.tr
import app.rork.p2dsiheyji1b9by4wsgetk.ui.AppVM
import app.rork.p2dsiheyji1b9by4wsgetk.ui.Screen
import app.rork.p2dsiheyji1b9by4wsgetk.ui.components.*
import app.rork.p2dsiheyji1b9by4wsgetk.ui.theme.Sanad
import kotlinx.coroutines.delay
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Composable
fun currencyLabel(vm: AppVM, code: String?): String {
    val c = vm.currencies.firstOrNull { it.code == code } ?: return code ?: "—"
    return c.code + " · " + loc(c.name_ar, c.name_en)
}

fun decimalsOf(vm: AppVM, code: String?): Int = vm.currencies.firstOrNull { it.code == code }?.decimals ?: 2

// ------------------------------------------------------------------ calculator

@Composable
fun CalculatorTab(vm: AppVM) {
    val lang = LocalLang.current
    var quote by remember { mutableStateOf<Quote?>(null) }
    var qError by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var pick by remember { mutableStateOf(false) }
    val from = vm.calcFrom
    val amount = parseAmount(vm.calcAmount)

    LaunchedEffect(from, vm.calcAmount, vm.dataVersion) {
        quote = null; qError = null
        if (from == null || amount == null || amount.signum() <= 0) { loading = false; return@LaunchedEffect }
        loading = true
        delay(350)
        try { quote = vm.repo.quote(from, "SDG", amount.toPlainString()) } catch (e: Throwable) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            qError = errorMessage(lang, e)
        }
        loading = false
    }

    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        LargeTitle(t("hello") + (vm.profile?.full_name?.substringBefore(' ')?.let { "، $it".takeIf { lang == "ar" } ?: ", $it" } ?: ""), t("tagline"))
        Scroll(bottomInset = false) {
            if (vm.settings.maintenance_mode) {
                Banner((if (lang == "ar") vm.settings.maintenance_message_ar else vm.settings.maintenance_message_en) ?: t("q_maintenance"), "warn")
                Spacer(Modifier.height(12.dp))
            }
            // You send
            Card {
                Text(t("you_send"), style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicTextField(
                        value = vm.calcAmount, onValueChange = { v -> vm.calcAmount = latin(v).filter { it.isDigit() || it == '.' || it == ',' }.take(12) },
                        singleLine = true, cursorBrush = SolidColor(Sanad.Blue),
                        textStyle = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Sanad.Text),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                    )
                    Row(
                        Modifier.clip(CircleShape).background(Sanad.Canvas).border(1.dp, Sanad.Line, CircleShape)
                            .clickable { pick = true }.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(from ?: t("select"), style = MaterialTheme.typography.titleMedium)
                        Icon(Icons.Outlined.ExpandMore, null, tint = Sanad.Secondary, modifier = Modifier.size(18.dp))
                    }
                }
                Text(currencyLabel(vm, from), style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary)
            }
            Spacer(Modifier.height(10.dp))
            // They receive
            Card {
                Text(t("they_receive"), style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                    Box(Modifier.weight(1f)) {
                        val q = quote
                        BigNumber(if (q?.status == "ok") money(q.receive_amount, decimalsOf(vm, "SDG")) else "—", if (q?.status == "ok") Sanad.Deep else Sanad.Secondary)
                    }
                    Text("SDG", style = MaterialTheme.typography.titleMedium, color = Sanad.Secondary)
                }
                Text(currencyLabel(vm, "SDG"), style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary)
            }
            Spacer(Modifier.height(12.dp))

            val q = quote
            when {
                loading -> Loading()
                qError != null -> Banner(qError!!, "error")
                q != null && q.status != "ok" -> Banner(
                    t("q_${q.status}").replace("%1", money(q.min_amount ?: q.max_amount, decimalsOf(vm, from)) + " " + (from ?: "")),
                    if (q.status == "below_min" || q.status == "above_max" || q.status == "invalid_amount") "warn" else "info",
                )
                q != null -> Group {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        KeyValue(t("rate"), "1 $from = ${rateText(q.rate)} SDG")
                        KeyValue(t("fees"), money(q.fee, decimalsOf(vm, from)) + " $from")
                        if (q.fee_configured == false) Text(t("no_fee_configured"), style = MaterialTheme.typography.bodySmall, color = Sanad.Amber)
                        KeyValue(t("total"), money(q.total, decimalsOf(vm, from)) + " $from", strong = true)
                        KeyValue(t("last_update"), dateText(q.rate_effective_at))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(t("estimate_note"), style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary)
            Spacer(Modifier.height(16.dp))
            PrimaryButton(t("start_inquiry"), {
                if (from != null && amount != null) vm.push(Screen.Review(from, amount.toPlainString()))
            }, enabled = quote?.status == "ok" && !loading)
        }
    }

    if (pick) PickerSheet(
        title = t("select_currency"),
        items = vm.currencies.filter { it.enabled && it.code != "SDG" },
        label = { it.code + " · " + loc(it.name_ar, it.name_en) },
        leading = { c -> vm.countries.firstOrNull { it.currency_code == c.code }?.flag },
        selected = { it.code == from },
        onPick = { vm.calcFrom = it.code }, onDismiss = { pick = false },
    )
}

// ------------------------------------------------------------------ beneficiaries

@Composable
fun BeneficiariesTab(vm: AppVM) {
    val uid = vm.uid ?: return
    val load = rememberLoad(vm.dataVersion) { vm.repo.beneficiaries(uid) to vm.repo.institutions() }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Box(Modifier.weight(1f)) { LargeTitle(t("beneficiaries")) }
            IconButton(onClick = { vm.push(Screen.BeneficiaryEdit(null)) }, modifier = Modifier.padding(end = 8.dp, bottom = 8.dp)) {
                Icon(Icons.Outlined.Add, t("add_beneficiary"), tint = Sanad.Blue)
            }
        }
        LoadView(load) { (list, insts) ->
            Scroll(bottomInset = false) {
                if (list.isEmpty()) {
                    Empty(t("no_beneficiaries"))
                    PrimaryButton(t("add_beneficiary"), { vm.push(Screen.BeneficiaryEdit(null)) })
                } else {
                    Group {
                        list.forEachIndexed { i, b ->
                            if (i > 0) Divider()
                            BeneficiaryRow(vm, b, insts) { vm.push(Screen.BeneficiaryEdit(b.id)) }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Banner(t("demo_warning"), "warn")
                }
            }
        }
    }
}

@Composable
private fun Initials(name: String) {
    Box(Modifier.size(40.dp).clip(CircleShape).background(Sanad.BlueSoft), contentAlignment = Alignment.Center) {
        Text(name.trim().take(1).uppercase(), color = Sanad.Blue, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BeneficiaryRow(vm: AppVM, b: Beneficiary, insts: List<Institution>, trailingSelected: Boolean? = null, onClick: () -> Unit) {
    val inst = insts.firstOrNull { it.id == b.institution_id }
    ListRow(
        title = b.full_name,
        subtitle = listOfNotNull(inst?.let { loc(it.name_ar, it.name_en) }, countryName(vm.countries, b.country_code)).joinToString(" · "),
        leading = { Initials(b.full_name) },
        trailing = when (trailingSelected) {
            true -> ({ Icon(Icons.Outlined.CheckCircle, null, tint = Sanad.Blue) })
            false -> ({ Box(Modifier.size(22.dp).clip(CircleShape).border(1.5.dp, Sanad.Line, CircleShape)) })
            null -> ({ Pill(t("demo_badge"), Sanad.AmberSoft, Sanad.Amber) })
        },
        onClick = if (trailingSelected == null) onClick else null,
    )
}

@Composable
fun BeneficiaryEditScreen(vm: AppVM, id: String?) {
    val uid = vm.uid ?: return
    val load = rememberLoad(id) {
        Triple(vm.repo.institutions(), vm.repo.fields(), if (id != null) vm.repo.beneficiaries(uid).firstOrNull { it.id == id } else null)
    }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(if (id == null) t("add_beneficiary") else t("edit_beneficiary"), onBack = { vm.pop() })
        LoadView(load) { (insts, fields, existing) -> BeneficiaryForm(vm, uid, id, insts, fields, existing) }
    }
}

@Composable
private fun BeneficiaryForm(vm: AppVM, uid: String, id: String?, insts: List<Institution>, fields: List<InstField>, b: Beneficiary?) {
    val lang = LocalLang.current
    var name by remember { mutableStateOf(b?.full_name ?: "") }
    var country by remember { mutableStateOf(b?.country_code ?: "SD") }
    var phoneCode by remember { mutableStateOf(b?.phone_code ?: "+249") }
    var phone by remember { mutableStateOf(b?.phone ?: "") }
    var relationship by remember { mutableStateOf(b?.relationship ?: "") }
    var instId by remember { mutableStateOf(b?.institution_id) }
    var accountType by remember { mutableStateOf(b?.account_type) }
    var values by remember { mutableStateOf<Map<String, String>>(b?.account_details?.mapValues { (_, v) -> (v as? JsonPrimitive)?.content ?: "" } ?: emptyMap()) }
    var errors by remember { mutableStateOf(mapOf<String, String>()) }
    var sheet by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val act = rememberAction()

    val available = insts.filter { it.enabled && it.country_code == country }
    val inst = insts.firstOrNull { it.id == instId }
    val instFields = fields.filter { it.institution_id == instId }.sortedBy { it.sort }

    Scroll {
        Banner(t("demo_warning"), "warn")
        Spacer(Modifier.height(8.dp))
        Field(t("full_name"), name, { name = it; errors = errors - "name" }, error = errors["name"])
        SelectField(t("receiving_country"), countryName(vm.countries, country), { sheet = "country" })
        Row(verticalAlignment = Alignment.Bottom) {
            SelectField(t("dial_code"), phoneCode, { sheet = "dial" }, modifier = Modifier.width(120.dp))
            Spacer(Modifier.width(8.dp))
            Field(t("phone") + " (" + t("optional") + ")", phone, { phone = latin(it) }, kb = Kb.Phone, modifier = Modifier.weight(1f))
        }
        Field(t("relationship") + " (" + t("optional") + ")", relationship, { relationship = it })
        if (available.isNotEmpty() || inst != null) {
            SelectField(t("institution"), inst?.let { loc(it.name_ar, it.name_en) }, { sheet = "inst" }, error = errors["inst"])
        }
        if (inst != null && inst.account_types.isNotEmpty()) {
            SectionLabel(t("account_type"))
            Segmented(inst.account_types.map { it to tr(lang, it) }, accountType ?: "", { accountType = it })
        }
        instFields.forEach { f ->
            Field(
                (if (lang == "ar") f.label_ar else f.label_en) + if (!f.required) " (" + t("optional") + ")" else "",
                values[f.field_key] ?: "",
                { v -> values = values + (f.field_key to v); errors = errors - f.field_key },
                kb = when (f.keyboard) { "number" -> Kb.Number; "phone" -> Kb.Phone; "email" -> Kb.Email; else -> Kb.Text },
                error = errors[f.field_key],
            )
        }
        act.error?.let { Banner(it, "error", Modifier.padding(vertical = 8.dp)) }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(t("save"), {
            val e = mutableMapOf<String, String>()
            if (name.trim().length < 3) e["name"] = tr(lang, "invalid_name")
            if (available.isNotEmpty() && instId == null) e["inst"] = tr(lang, "required")
            val details = mutableMapOf<String, JsonPrimitive>()
            instFields.forEach { f ->
                val v = latin(values[f.field_key]?.trim() ?: "")
                when {
                    v.isEmpty() && f.required -> e[f.field_key] = tr(lang, "required")
                    v.isEmpty() -> {}
                    f.min_length != null && v.length < f.min_length -> e[f.field_key] = tr(lang, "required")
                    f.max_length != null && v.length > f.max_length -> e[f.field_key] = tr(lang, "required")
                    f.pattern != null && runCatching { !Regex(f.pattern).matches(v) }.getOrDefault(false) ->
                        e[f.field_key] = if (lang == "ar") "الصيغة غير صحيحة" else "Invalid format"
                    else -> details[f.field_key] = JsonPrimitive(v)
                }
            }
            errors = e
            if (e.isNotEmpty()) return@PrimaryButton
            val body = jsonOf(
                "user_id" to uid, "full_name" to name.trim(), "country_code" to country,
                "phone_code" to phoneCode.ifBlank { null }, "phone" to digitsOnly(phone).ifBlank { null },
                "relationship" to relationship.trim().ifBlank { null },
                "institution_id" to instId, "account_type" to (accountType ?: inst?.account_types?.firstOrNull()),
                "account_details" to JsonObject(details), "is_demo" to true,
            )
            act.run(onDone = { vm.bump(); vm.pop() }) { vm.repo.saveBeneficiary(id, body) }
        }, loading = act.busy)
        if (id != null) {
            Spacer(Modifier.height(8.dp))
            SecondaryButton(t("delete"), { confirmDelete = true }, color = Sanad.Red)
        }
    }

    if (confirmDelete) Confirm(t("delete_beneficiary_q"), t("delete"), {
        act.run(onDone = { vm.bump(); vm.pop() }) { vm.repo.deleteBeneficiary(id!!) }
    }, { confirmDelete = false })

    when (sheet) {
        "country" -> CountrySheet(vm.countries, t("receiving_country"), country, onPick = {
            if (it.code != country) { country = it.code; instId = null; accountType = null; values = emptyMap(); phoneCode = it.dial_code }
        }, onDismiss = { sheet = null })
        "dial" -> CountrySheet(vm.countries, t("dial_code"), null, showDial = true, onPick = { phoneCode = it.dial_code }, onDismiss = { sheet = null })
        "inst" -> PickerSheet(
            title = t("institution"), items = available,
            label = { loc(it.name_ar, it.name_en) },
            sub = { tr(lang, it.kind) },
            selected = { it.id == instId },
            onPick = { if (it.id != instId) { instId = it.id; accountType = it.account_types.firstOrNull(); values = emptyMap(); errors = errors - "inst" } },
            onDismiss = { sheet = null },
        )
    }
}

// ------------------------------------------------------------------ review and submit

@Composable
fun ReviewScreen(vm: AppVM, from: String, amount: String) {
    val uid = vm.uid ?: return
    val load = rememberLoad(vm.dataVersion) {
        Triple(vm.repo.quote(from, "SDG", amount), vm.repo.beneficiaries(uid), vm.repo.institutions())
    }
    var selected by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf("") }
    val act = rememberAction()
    val d = decimalsOf(vm, from)

    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("review_title"), onBack = { vm.pop() })
        LoadView(load) { (q, bens, insts) ->
            if (selected == null && bens.size == 1) selected = bens.first().id
            Scroll {
                SectionLabel(t("summary"))
                if (q.status != "ok") {
                    Banner(t("q_${q.status}").replace("%1", money(q.min_amount ?: q.max_amount, d)), "warn")
                } else {
                    Card {
                        KeyValue(t("you_send"), money(q.amount, d) + " $from")
                        KeyValue(t("rate"), "1 $from = ${rateText(q.rate)} SDG")
                        KeyValue(t("fees"), money(q.fee, d) + " $from")
                        KeyValue(t("total"), money(q.total, d) + " $from", strong = true)
                        Divider()
                        KeyValue(t("they_receive"), money(q.receive_amount, decimalsOf(vm, "SDG")) + " SDG", strong = true)
                        KeyValue(t("last_update"), dateText(q.rate_effective_at))
                    }
                }
                Spacer(Modifier.height(8.dp))
                SectionLabel(t("choose_beneficiary"))
                if (bens.isEmpty()) {
                    Empty(t("no_beneficiaries"))
                } else Group {
                    bens.forEachIndexed { i, b ->
                        if (i > 0) Divider()
                        Box(Modifier.clickable { selected = b.id }) {
                            BeneficiaryRow(vm, b, insts, trailingSelected = selected == b.id) { selected = b.id }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                SecondaryButton(t("add_beneficiary"), { vm.push(Screen.BeneficiaryEdit(null)) })
                Field(t("your_note"), note, { note = it.take(500) }, singleLine = false)
                Spacer(Modifier.height(8.dp))
                Banner(t("submit_note"))
                act.error?.let { Banner(it, "error", Modifier.padding(vertical = 8.dp)) }
                Spacer(Modifier.height(16.dp))
                PrimaryButton(t("submit_inquiry"), {
                    val ben = selected ?: return@PrimaryButton
                    var newId = ""
                    act.run(onDone = { vm.bump(); vm.popTo(Screen.Submitted(newId)) }) {
                        newId = vm.repo.submitInquiry(from, "SDG", amount, ben, note.trim().ifBlank { null })
                    }
                }, enabled = q.status == "ok" && selected != null, loading = act.busy)
            }
        }
    }
}

@Composable
fun SubmittedScreen(vm: AppVM, id: String) {
    val load = rememberLoad(id) { vm.repo.inquiry(id) }
    Column(
        Modifier.fillMaxSize().background(Sanad.Canvas).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(84.dp).clip(CircleShape).background(Sanad.GreenSoft), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.CheckCircle, null, tint = Sanad.Green, modifier = Modifier.size(44.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(t("submitted"), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(t("reference"), color = Sanad.Secondary)
        Text(load.data?.reference ?: "…", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Sanad.Blue)
        Spacer(Modifier.height(16.dp))
        Text(t("submit_note"), color = Sanad.Secondary, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(32.dp))
        PrimaryButton(t("view_inquiry"), { vm.popTo(Screen.InquiryDetail(id)) })
        Spacer(Modifier.height(10.dp))
        SecondaryButton(t("done"), { vm.popTo(null); vm.tab = 1 })
    }
}

// ------------------------------------------------------------------ inquiries

@Composable
fun InquiryRow(vm: AppVM, q: Inquiry, onClick: () -> Unit) {
    ListRow(
        title = q.reference,
        subtitle = money(q.amount, decimalsOf(vm, q.from_code)) + " ${q.from_code} → " + money(q.receive_amount, 2) + " ${q.to_code}\n" + dateText(q.created_at),
        trailing = { StatusPill(q.status) },
        onClick = onClick,
    )
}

@Composable
fun InquiriesTab(vm: AppVM) {
    val uid = vm.uid ?: return
    val load = rememberLoad(vm.dataVersion) { vm.repo.myInquiries(uid) }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        LargeTitle(t("my_inquiries"))
        LoadView(load) { list ->
            Scroll(bottomInset = false) {
                if (list.isEmpty()) {
                    Empty(t("no_inquiries"))
                    PrimaryButton(t("start_inquiry"), { vm.tab = 0 })
                } else Group {
                    list.forEachIndexed { i, q ->
                        if (i > 0) Divider()
                        InquiryRow(vm, q) { vm.push(Screen.InquiryDetail(q.id)) }
                    }
                }
            }
        }
    }
}

@Composable
fun InquirySnapshot(vm: AppVM, q: Inquiry) {
    val d = decimalsOf(vm, q.from_code)
    Card {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(t("reference"), style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary)
                Text(q.reference, style = MaterialTheme.typography.titleLarge, color = Sanad.Blue)
            }
            StatusPill(q.status)
        }
        Spacer(Modifier.height(8.dp))
        KeyValue(t("you_send"), money(q.amount, d) + " ${q.from_code}")
        KeyValue(t("rate"), "1 ${q.from_code} = ${rateText(q.rate)} ${q.to_code}")
        KeyValue(t("fees"), money(q.fee, d) + " ${q.from_code}")
        KeyValue(t("total"), money(q.total, d) + " ${q.from_code}", strong = true)
        KeyValue(t("they_receive"), money(q.receive_amount, decimalsOf(vm, q.to_code)) + " ${q.to_code}", strong = true)
        KeyValue(t("last_update"), dateText(q.rate_effective_at))
        KeyValue(t("submitted_at"), dateText(q.created_at))
        Text(t("snapshot_note"), style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary, modifier = Modifier.padding(top = 6.dp))
    }
    Spacer(Modifier.height(10.dp))
    val b = q.beneficiary_snapshot
    Card {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(t("beneficiary"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Pill(t("demo_badge"), Sanad.AmberSoft, Sanad.Amber)
        }
        KeyValue(t("full_name"), b.str("full_name") ?: "—")
        KeyValue(t("receiving_country"), countryName(vm.countries, b.str("country")) ?: "—")
        b.str("institution_en")?.let { KeyValue(t("institution"), loc(b.str("institution_ar"), it)) }
        b.str("account_type")?.let { KeyValue(t("account_type"), t(it)) }
        (b["account_details"] as? JsonObject)?.forEach { (k, v) -> KeyValue(k, (v as? JsonPrimitive)?.content ?: "") }
        b.str("phone")?.takeIf { it.isNotBlank() }?.let { KeyValue(t("phone"), it) }
    }
    q.customer_note?.let {
        Spacer(Modifier.height(10.dp))
        Card { Text(t("your_note"), style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary); Text(it) }
    }
}

@Composable
fun StatusTimeline(events: List<StatusEvent>) {
    Group {
        Column(Modifier.padding(16.dp)) {
            events.forEachIndexed { i, e ->
                Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(bottom = if (i < events.lastIndex) 12.dp else 0.dp)) {
                    Box(Modifier.padding(top = 5.dp).size(10.dp).clip(CircleShape).background(if (i == events.lastIndex) Sanad.Blue else Sanad.Line))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(t("st_${e.status}"), style = MaterialTheme.typography.titleMedium)
                        Text(dateText(e.created_at) + (e.changed_by_email?.let { " · $it" } ?: ""), style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary)
                        e.note?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }
    }
}

@Composable
fun InquiryDetailScreen(vm: AppVM, id: String) {
    val load = rememberLoad(id, vm.dataVersion) { vm.repo.inquiry(id) to vm.repo.history(id) }
    var confirm by remember { mutableStateOf(false) }
    val act = rememberAction()
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("inquiry_details"), onBack = { vm.pop() })
        LoadView(load) { (q, events) ->
            if (q == null) { Empty(t("empty")); return@LoadView }
            Scroll {
                InquirySnapshot(vm, q)
                SectionLabel(t("status_history"), Modifier.padding(top = 8.dp))
                StatusTimeline(events)
                act.error?.let { Banner(it, "error", Modifier.padding(vertical = 8.dp)) }
                if (q.status == "new") {
                    Spacer(Modifier.height(16.dp))
                    SecondaryButton(t("cancel_inquiry"), { confirm = true }, color = Sanad.Red)
                }
            }
        }
    }
    if (confirm) Confirm(t("cancel_inquiry_q"), t("cancel_inquiry"), {
        act.run(onDone = { vm.bump(); load.reload() }) { vm.repo.cancelInquiry(id) }
    }, { confirm = false })
}

// ------------------------------------------------------------------ account

@Composable
fun VerificationPill(status: String) {
    val (bg, fg) = when (status) {
        "verified" -> Sanad.GreenSoft to Sanad.Green
        "rejected" -> Sanad.RedSoft to Sanad.Red
        "pending" -> Sanad.AmberSoft to Sanad.Amber
        else -> Sanad.Surface to Sanad.Secondary
    }
    Pill(t("v_$status"), bg, fg)
}

@Composable
fun SupportGroup(vm: AppVM) {
    val ctx = LocalContext.current
    val s = vm.settings
    Group {
        if (s.whatsapp.isNullOrBlank() && s.phone.isNullOrBlank() && s.support_email.isNullOrBlank()) {
            ListRow(t("no_support_contact"))
        }
        s.whatsapp?.takeIf { it.isNotBlank() }?.let { w -> ListRow(t("whatsapp"), w, onClick = { openWhatsApp(ctx, w) }) }
        s.phone?.takeIf { it.isNotBlank() }?.let { p -> Divider(); ListRow(t("call"), p, onClick = { dial(ctx, p) }) }
        s.support_email?.takeIf { it.isNotBlank() }?.let { e -> Divider(); ListRow(t("email"), e, onClick = { sendEmail(ctx, e, "Sanad") }) }
        s.address?.takeIf { it.isNotBlank() }?.let { a -> Divider(); ListRow(t("address"), a) }
    }
}

@Composable
fun AccountTab(vm: AppVM) {
    val p = vm.profile
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmOut by remember { mutableStateOf(false) }
    val act = rememberAction()
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        LargeTitle(t("tab_account"))
        Scroll(bottomInset = false) {
            Card {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).clip(CircleShape).background(Sanad.Blue), contentAlignment = Alignment.Center) {
                        Text((p?.full_name ?: p?.email ?: "S").take(1).uppercase(), color = androidx.compose.ui.graphics.Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p?.full_name ?: "—", style = MaterialTheme.typography.titleMedium)
                        Text(p?.email ?: "", style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary)
                    }
                }
                Spacer(Modifier.height(8.dp))
                KeyValue(t("customer_ref"), p?.customer_ref ?: "—")
                KeyValue(t("phone"), listOfNotNull(p?.phone_code, p?.phone).joinToString(" ").ifBlank { "—" })
                KeyValue(t("residence"), countryName(vm.countries, p?.residence_country) ?: "—")
                Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(t("verification"), color = Sanad.Secondary, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    VerificationPill(vm.identity?.verification_status ?: "not_submitted")
                }
            }
            Spacer(Modifier.height(12.dp))
            Group {
                ListRow(t("edit_profile"), onClick = { vm.push(Screen.ProfileEdit) })
                if (vm.isAdmin) { Divider(); ListRow(t("admin_panel"), onClick = { vm.adminMode = true; vm.tab = 0 }) }
            }
            SectionLabel(t("language"), Modifier.padding(top = 12.dp))
            Segmented(listOf("ar" to "العربية", "en" to "English"), vm.lang, { l ->
                vm.setLanguage(l)
                val uid = vm.uid
                if (uid != null && p != null) act.run { vm.repo.updateProfile(uid, jsonOf("preferred_language" to l)) }
            })
            SectionLabel(t("support"), Modifier.padding(top = 12.dp))
            SupportGroup(vm)
            Spacer(Modifier.height(12.dp))
            Group {
                ListRow(t("privacy"), onClick = { vm.push(Screen.Privacy) })
                Divider()
                ListRow(t("sign_out"), onClick = { confirmOut = true })
            }
            Spacer(Modifier.height(12.dp))
            act.error?.let { Banner(it, "error", Modifier.padding(vertical = 8.dp)) }
            if (!vm.isAdmin) TextButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) { Text(t("delete_account"), color = Sanad.Red) }
            Text(t("version") + " 1.0", style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
    }
    if (confirmOut) Confirm(t("sign_out") + "?", t("sign_out"), { vm.signOut() }, { confirmOut = false })
    if (confirmDelete) Confirm(t("delete_account_q"), t("delete_account"), {
        act.run(onDone = { vm.localSignedOut() }) { vm.repo.deleteMyAccount() }
    }, { confirmDelete = false })
}

@Composable
fun ProfileEditScreen(vm: AppVM) {
    val p = vm.profile ?: return
    val lang = LocalLang.current
    var name by remember { mutableStateOf(p.full_name ?: "") }
    var nationality by remember { mutableStateOf(p.nationality ?: "SD") }
    var dob by remember { mutableStateOf(p.date_of_birth ?: "") }
    var phoneCode by remember { mutableStateOf(p.phone_code ?: "") }
    var phone by remember { mutableStateOf(p.phone ?: "") }
    var residence by remember { mutableStateOf(p.residence_country) }
    val idr = vm.identity
    var docType by remember { mutableStateOf(idr?.doc_type ?: "passport") }
    var docNumber by remember { mutableStateOf(idr?.doc_number ?: "") }
    var issuing by remember { mutableStateOf(idr?.issuing_country ?: "SD") }
    var expiry by remember { mutableStateOf(idr?.expiry_date ?: "") }
    var sheet by remember { mutableStateOf<String?>(null) }
    var errors by remember { mutableStateOf(mapOf<String, String>()) }
    val act = rememberAction()

    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("edit_profile"), onBack = { vm.pop() })
        Scroll {
            SectionLabel(t("reg_personal"))
            Field(t("full_name"), name, { name = it }, error = errors["name"])
            SelectField(t("nationality"), countryName(vm.countries, nationality), { sheet = "nat" })
            Field(t("dob"), dob, { dob = it }, hint = t("date_format"), error = errors["dob"])
            SectionLabel(t("reg_contact"))
            SelectField(t("residence"), residence?.let { countryName(vm.countries, it) }, { sheet = "res" })
            Row(verticalAlignment = Alignment.Bottom) {
                SelectField(t("dial_code"), phoneCode.ifBlank { null }, { sheet = "dial" }, modifier = Modifier.width(120.dp))
                Spacer(Modifier.width(8.dp))
                Field(t("phone"), phone, { phone = latin(it) }, kb = Kb.Phone, error = errors["phone"], modifier = Modifier.weight(1f))
            }
            SectionLabel(t("reg_identity"))
            Segmented(
                listOf("passport" to t("passport"), "national_id" to t("national_id"), "residence_permit" to t("residence_permit")),
                docType, { docType = it },
            )
            Field(t("doc_number") + " (" + t("optional") + ")", docNumber, { docNumber = it.trim() })
            SelectField(t("issuing_country"), countryName(vm.countries, issuing), { sheet = "iss" })
            Field(t("expiry") + " (" + t("optional") + ")", expiry, { expiry = it }, hint = t("date_format"), error = errors["exp"])
            act.error?.let { Banner(it, "error", Modifier.padding(vertical = 8.dp)) }
            Spacer(Modifier.height(16.dp))
            PrimaryButton(t("save"), {
                val e = mutableMapOf<String, String>()
                if (name.trim().split(Regex("\\s+")).size < 2) e["name"] = tr(lang, "invalid_name")
                if (!validDate(dob)) e["dob"] = tr(lang, "invalid_date")
                val d = digitsOnly(phone).trimStart('0')
                if (d.length !in 6..14) e["phone"] = tr(lang, "invalid_phone")
                if (expiry.isNotBlank() && !validDate(expiry)) e["exp"] = tr(lang, "invalid_date")
                errors = e
                if (e.isNotEmpty()) return@PrimaryButton
                val uid = vm.uid ?: return@PrimaryButton
                val identityChanged = docNumber.isNotBlank() && (idr == null || idr.doc_number != docNumber || idr.doc_type != docType ||
                    idr.issuing_country != issuing || (idr.expiry_date ?: "") != expiry.trim())
                act.run(onDone = { vm.pop() }) {
                    vm.repo.updateProfile(uid, jsonOf(
                        "full_name" to name.trim(), "nationality" to nationality, "date_of_birth" to latin(dob.trim()),
                        "residence_country" to residence, "phone_code" to phoneCode, "phone" to d,
                    ))
                    if (identityChanged) vm.repo.saveIdentity(jsonOf(
                        "user_id" to uid, "doc_type" to docType, "doc_number" to latin(docNumber),
                        "issuing_country" to issuing, "expiry_date" to expiry.trim().ifBlank { null }?.let { latin(it) },
                    ))
                    vm.refreshProfile()
                }
            }, loading = act.busy)
        }
    }
    when (sheet) {
        "nat" -> CountrySheet(vm.countries, t("nationality"), nationality, onPick = { nationality = it.code }, onDismiss = { sheet = null })
        "res" -> CountrySheet(vm.countries, t("residence"), residence, onPick = { residence = it.code }, onDismiss = { sheet = null })
        "dial" -> CountrySheet(vm.countries, t("dial_code"), null, showDial = true, onPick = { phoneCode = it.dial_code }, onDismiss = { sheet = null })
        "iss" -> CountrySheet(vm.countries, t("issuing_country"), issuing, onPick = { issuing = it.code }, onDismiss = { sheet = null })
    }
}

@Composable
fun PrivacyScreen(vm: AppVM) {
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("privacy"), onBack = { vm.pop() })
        Scroll {
            Card { Text(t("privacy_text"), style = MaterialTheme.typography.bodyLarge) }
            Spacer(Modifier.height(12.dp))
            Banner(t("prototype_note"))
            Spacer(Modifier.height(8.dp))
            Banner(t("demo_warning"), "warn")
        }
    }
}
