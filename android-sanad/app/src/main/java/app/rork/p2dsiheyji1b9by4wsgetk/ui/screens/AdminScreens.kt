package app.rork.p2dsiheyji1b9by4wsgetk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.p2dsiheyji1b9by4wsgetk.data.AdminUser
import app.rork.p2dsiheyji1b9by4wsgetk.data.Country
import app.rork.p2dsiheyji1b9by4wsgetk.data.Currency
import app.rork.p2dsiheyji1b9by4wsgetk.data.Fee
import app.rork.p2dsiheyji1b9by4wsgetk.data.InstField
import app.rork.p2dsiheyji1b9by4wsgetk.data.Note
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
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private val STATUSES = listOf("new", "under_review", "contacted", "closed", "cancelled")

private fun JsonObject.num(key: String): String = (this[key] as? JsonPrimitive)?.content ?: "0"
private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject
private fun JsonObject.arr(key: String): List<JsonObject> = (this[key] as? JsonArray)?.mapNotNull { it as? JsonObject } ?: emptyList()

/** Turns a typed number into a plain decimal string, or null when empty. Throws on garbage. */
private fun numOrNull(s: String): String? {
    if (s.isBlank()) return null
    return parseAmount(s)?.toPlainString() ?: throw IllegalArgumentException("bad_number")
}

private fun canEdit(vm: AppVM) = vm.role == "super_admin" || vm.role == "admin"

@Composable
private fun roleLabel(role: String?): String = when (role) {
    "super_admin" -> t("super_admin")
    "admin" -> t("admin")
    "support" -> t("support_role")
    else -> "—"
}

@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clip(CircleShape)
            .background(if (selected) Sanad.Blue else Sanad.Canvas)
            .border(1.dp, if (selected) Sanad.Blue else Sanad.Line, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = if (selected) androidx.compose.ui.graphics.Color.White else Sanad.Text, maxLines = 1) }
}

@Composable
private fun AddButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) { Icon(Icons.Outlined.Add, t("add"), tint = Sanad.Blue) }
}

@Composable
private fun EditorDialog(title: String, busy: Boolean, error: String?, onSave: () -> Unit, onDismiss: () -> Unit, extra: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState())) {
                content()
                error?.let { Banner(it, "error", Modifier.padding(top = 8.dp)) }
            }
        },
        confirmButton = { TextButton(onClick = onSave, enabled = !busy) { Text(if (busy) t("loading") else t("save"), color = Sanad.Blue) } },
        dismissButton = {
            Row {
                extra?.invoke()
                TextButton(onClick = onDismiss, enabled = !busy) { Text(t("cancel"), color = Sanad.Secondary) }
            }
        },
        containerColor = Sanad.Canvas,
        shape = RoundedCornerShape(20.dp),
    )
}

@Composable
private fun SearchBox(value: String, onChange: (String) -> Unit, hint: String) {
    Field(label = t("search"), value = value, onChange = onChange, hint = hint)
}

/** Debounces a text value for queries. */
@Composable
private fun debounced(value: String): String {
    var applied by remember { mutableStateOf(value) }
    LaunchedEffect(value) { delay(350); applied = value }
    return applied
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier, accent: Boolean = false) {
    Column(
        modifier.clip(RoundedCornerShape(Sanad.Radius)).background(if (accent) Sanad.BlueSoft else Sanad.Surface).padding(16.dp),
    ) {
        Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = if (accent) Sanad.Blue else Sanad.Text)
        Text(label, style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary, maxLines = 2)
    }
}

// ================================================================== overview

@Composable
fun AdminOverviewTab(vm: AppVM) {
    val lang = LocalLang.current
    val load = rememberLoad(vm.dataVersion) { vm.repo.overview() }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        LargeTitle(t("admin_panel"), roleLabel(vm.role) + " · " + (vm.profile?.email ?: ""))
        LoadView(load) { o ->
            Scroll(bottomInset = false) {
                if (o.num("pairs_with_rate") == "0") {
                    Banner(
                        if (lang == "ar") "لا يوجد سعر صرف حالي لأي عملة. أدخل الأسعار من تبويب الأسعار ليتمكن العملاء من الاستفسار."
                        else "No current exchange rate is set. Add rates in Pricing so customers can send inquiries.",
                        "warn", Modifier.padding(bottom = 12.dp),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile(t("customers"), o.num("customers"), Modifier.weight(1f))
                    MetricTile(t("new_7d"), o.num("new_customers_7d"), Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile(t("inquiries"), o.num("inquiries"), Modifier.weight(1f))
                    MetricTile(t("st_new"), o.num("new"), Modifier.weight(1f), accent = true)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile(t("active_currencies"), o.num("active_currencies"), Modifier.weight(1f))
                    MetricTile(t("active_pairs"), o.num("active_pairs"), Modifier.weight(1f))
                    MetricTile(t("pairs_with_rate"), o.num("pairs_with_rate"), Modifier.weight(1f))
                }
                SectionLabel(t("by_status"), Modifier.padding(top = 12.dp))
                Group {
                    STATUSES.forEachIndexed { i, s ->
                        if (i > 0) Divider()
                        ListRow(t("st_$s"), trailing = { Text(o.num(s), style = MaterialTheme.typography.titleMedium) }, onClick = { vm.tab = 1 })
                    }
                }
                Spacer(Modifier.height(12.dp))
                SecondaryButton(t("retry"), { load.reload() })
            }
        }
    }
}

// ================================================================== inquiries

@Composable
fun AdminInquiriesTab(vm: AppVM) {
    var status by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    val q = debounced(search)
    val load = rememberLoad(status, q, vm.dataVersion) { vm.repo.allInquiries(status, q) }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        LargeTitle(t("tab_requests"))
        Column(Modifier.padding(horizontal = 20.dp)) {
            SearchBox(search, { search = it }, t("search_reference"))
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip(t("all"), status == null) { status = null }
                STATUSES.forEach { s -> Chip(t("st_$s"), status == s) { status = s } }
            }
        }
        LoadView(load) { list ->
            Scroll(bottomInset = false) {
                if (list.isEmpty()) Empty(t("no_inquiries"))
                else Group {
                    list.forEachIndexed { i, r ->
                        if (i > 0) Divider()
                        val name = r.customer_snapshot.str("full_name")
                        ListRow(
                            title = r.reference + (name?.let { " · $it" } ?: ""),
                            subtitle = money(r.amount, decimalsOf(vm, r.from_code)) + " ${r.from_code} → ${r.to_code}\n" + dateText(r.created_at),
                            trailing = { StatusPill(r.status) },
                            onClick = { vm.push(Screen.AdminInquiry(r.id)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminInquiryScreen(vm: AppVM, id: String) {
    val ctx = LocalContext.current
    val load = rememberLoad(id, vm.dataVersion) { Triple(vm.repo.inquiry(id), vm.repo.history(id), vm.repo.requestNotes(id)) }
    val act = rememberAction()
    var newStatus by remember { mutableStateOf<String?>(null) }
    var statusNote by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf<JsonObject?>(null) }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("inquiry_details"), onBack = { vm.pop() })
        LoadView(load) { (q, events, notes) ->
            if (q == null) { Empty(t("empty")); return@LoadView }
            Scroll {
                val c = q.customer_snapshot
                Card(onClick = q.user_id?.let { uid -> { vm.push(Screen.AdminCustomer(uid)) } }) {
                    Text(t("customer"), style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary)
                    Text(c.str("full_name") ?: "—", style = MaterialTheme.typography.titleMedium)
                    Text(
                        listOfNotNull(c.str("customer_ref"), countryName(vm.countries, c.str("residence_country"))).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary,
                    )
                }
                Spacer(Modifier.height(10.dp))
                InquirySnapshot(vm, q)

                SectionLabel(t("contact_customer"), Modifier.padding(top = 12.dp))
                val ct = contact
                if (ct == null) {
                    SecondaryButton(t("show_contact"), { act.run { contact = vm.repo.requestContact(id) } })
                } else Group {
                    val phone = ct.str("phone")?.takeIf { it.isNotBlank() }
                    val email = ct.str("email")?.takeIf { it.isNotBlank() }
                    phone?.let { p ->
                        ListRow(t("whatsapp"), p, onClick = { openWhatsApp(ctx, p) })
                        Divider()
                        ListRow(t("call"), p, onClick = { dial(ctx, p) })
                    }
                    email?.let { e ->
                        if (phone != null) Divider()
                        ListRow(t("email"), e, onClick = { sendEmail(ctx, e, "Sanad " + q.reference) })
                    }
                    if (phone == null && email == null) ListRow(t("none"))
                }

                SectionLabel(t("change_status"), Modifier.padding(top = 12.dp))
                Card {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        STATUSES.forEach { s -> Chip(t("st_$s"), (newStatus ?: q.status) == s) { newStatus = s } }
                    }
                    Field(t("your_note"), statusNote, { statusNote = it }, singleLine = false)
                    val ns = newStatus
                    PrimaryButton(
                        t("save"),
                        { if (ns != null) act.run(onDone = { newStatus = null; statusNote = ""; vm.bump() }) { vm.repo.updateRequestStatus(id, ns, statusNote.trim().ifBlank { null }) } },
                        enabled = ns != null && ns != q.status, loading = act.busy,
                    )
                }
                act.error?.let { Banner(it, "error", Modifier.padding(top = 8.dp)) }

                SectionLabel(t("status_history"), Modifier.padding(top = 12.dp))
                StatusTimeline(events)

                SectionLabel(t("internal_notes"), Modifier.padding(top = 12.dp))
                NotesBlock(notes, note, { note = it }, act.busy) {
                    val text = note.trim()
                    if (text.isNotEmpty()) act.run(onDone = { note = ""; load.reload() }) { vm.repo.addRequestNote(id, text) }
                }
            }
        }
    }
}

@Composable
private fun NotesBlock(notes: List<Note>, value: String, onChange: (String) -> Unit, busy: Boolean, onAdd: () -> Unit) {
    if (notes.isNotEmpty()) Group {
        notes.forEachIndexed { i, n ->
            if (i > 0) Divider()
            ListRow(n.note, dateText(n.created_at) + (n.admin_email?.let { " · $it" } ?: ""))
        }
    }
    Field(t("add_note"), value, onChange, singleLine = false)
    SecondaryButton(t("add_note"), onAdd, enabled = !busy && value.isNotBlank())
}

// ================================================================== customers

@Composable
fun AdminCustomersTab(vm: AppVM) {
    var search by remember { mutableStateOf("") }
    val q = debounced(search)
    val load = rememberLoad(q, vm.dataVersion) { vm.repo.adminCustomers(q.trim().ifBlank { null }) }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        LargeTitle(t("tab_customers"))
        Column(Modifier.padding(horizontal = 20.dp)) { SearchBox(search, { search = it }, t("search_customers")) }
        LoadView(load) { list ->
            Scroll(bottomInset = false) {
                if (list.isEmpty()) Empty(t("empty"))
                else Group {
                    list.forEachIndexed { i, c ->
                        if (i > 0) Divider()
                        ListRow(
                            title = (c.full_name ?: c.email_masked ?: c.customer_ref),
                            subtitle = listOfNotNull(c.customer_ref, c.email_masked, c.phone_masked).joinToString(" · ") +
                                "\n" + t("requests_count") + ": " + c.inquiries +
                                (if (c.registration_step < 4) " · " + t("incomplete") else ""),
                            trailing = {
                                if (c.status == "suspended") Pill(t("suspend"), Sanad.RedSoft, Sanad.Red)
                                else VerificationPill(c.verification)
                            },
                            onClick = { vm.push(Screen.AdminCustomer(c.id)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCustomerScreen(vm: AppVM, id: String) {
    val load = rememberLoad(id, vm.dataVersion) { vm.repo.adminCustomer(id) }
    val act = rememberAction()
    var revealed by remember { mutableStateOf<JsonObject?>(null) }
    var note by remember { mutableStateOf("") }
    var confirmSuspend by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("customer"), onBack = { vm.pop() })
        LoadView(load) { c ->
            val status = c.str("status") ?: "active"
            Scroll {
                Card {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(c.str("full_name") ?: "—", style = MaterialTheme.typography.titleLarge)
                            Text(c.str("customer_ref") ?: "", style = MaterialTheme.typography.bodyMedium, color = Sanad.Blue)
                        }
                        if (status == "suspended") Pill(t("suspend"), Sanad.RedSoft, Sanad.Red) else Pill(t("active"), Sanad.GreenSoft, Sanad.Green)
                    }
                    Spacer(Modifier.height(8.dp))
                    val r = revealed
                    KeyValue(t("email"), r?.str("email") ?: c.str("email") ?: "—")
                    KeyValue(t("phone"), r?.str("phone") ?: c.str("phone") ?: "—")
                    KeyValue(t("dob"), r?.str("date_of_birth") ?: c.str("date_of_birth") ?: "—")
                    KeyValue(t("nationality"), countryName(vm.countries, c.str("nationality")) ?: "—")
                    KeyValue(t("residence"), countryName(vm.countries, c.str("residence_country")) ?: "—")
                    KeyValue(t("registration"), if ((c.str("registration_step")?.toIntOrNull() ?: 0) >= 4) t("complete") else t("incomplete"))
                    KeyValue(t("submitted_at"), dateText(c.str("created_at")))
                }
                if (vm.role == "super_admin" && revealed == null) {
                    Spacer(Modifier.height(8.dp))
                    SecondaryButton(t("reveal"), { act.run { revealed = vm.repo.revealCustomer(id) } })
                    Text(t("reveal_note"), style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary, modifier = Modifier.padding(top = 4.dp, start = 4.dp))
                }

                SectionLabel(t("documents"), Modifier.padding(top = 12.dp))
                val idn = c.obj("identity")
                if (idn == null) Card { Text(t("v_not_submitted"), color = Sanad.Secondary) }
                else Card {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(t(idn.str("doc_type") ?: "passport"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        VerificationPill(idn.str("verification_status") ?: "pending")
                    }
                    KeyValue(t("doc_number"), revealed?.str("doc_number") ?: idn.str("doc_number") ?: "—")
                    KeyValue(t("issuing_country"), countryName(vm.countries, idn.str("issuing_country")) ?: "—")
                    KeyValue(t("expiry"), idn.str("expiry_date") ?: "—")
                    if (canEdit(vm)) Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 8.dp)) {
                        SecondaryButton(t("verify"), { act.run(onDone = { load.reload() }) { vm.repo.setIdentityStatus(id, "verified") } }, Modifier.weight(1f), color = Sanad.Green)
                        SecondaryButton(t("reject"), { act.run(onDone = { load.reload() }) { vm.repo.setIdentityStatus(id, "rejected") } }, Modifier.weight(1f), color = Sanad.Red)
                    }
                }
                act.error?.let { Banner(it, "error", Modifier.padding(top = 8.dp)) }

                val reqs = c.arr("requests")
                SectionLabel(t("inquiries") + " (${reqs.size})", Modifier.padding(top = 12.dp))
                if (reqs.isEmpty()) Card { Text(t("no_inquiries"), color = Sanad.Secondary) }
                else Group {
                    reqs.forEachIndexed { i, r ->
                        if (i > 0) Divider()
                        ListRow(
                            r.str("reference") ?: "",
                            money(r.str("amount"), decimalsOf(vm, r.str("from"))) + " ${r.str("from")} → ${r.str("to")} · " + dateText(r.str("created_at")),
                            trailing = { StatusPill(r.str("status") ?: "new") },
                            onClick = { r.str("id")?.let { vm.push(Screen.AdminInquiry(it)) } },
                        )
                    }
                }

                val bens = c.arr("beneficiaries")
                SectionLabel(t("beneficiaries") + " (${bens.size})", Modifier.padding(top = 12.dp))
                if (bens.isEmpty()) Card { Text(t("no_beneficiaries"), color = Sanad.Secondary) }
                else Group {
                    bens.forEachIndexed { i, b ->
                        if (i > 0) Divider()
                        ListRow(
                            b.str("full_name") ?: "—",
                            listOfNotNull(
                                countryName(vm.countries, b.str("country")),
                                b.str("institution_en")?.let { loc(b.str("institution_ar"), it) },
                                b.str("phone")?.takeIf { it.isNotBlank() },
                            ).joinToString(" · "),
                            trailing = { Pill(t("demo_badge"), Sanad.AmberSoft, Sanad.Amber) },
                        )
                    }
                }

                SectionLabel(t("internal_notes"), Modifier.padding(top = 12.dp))
                val notes = c.arr("notes").map { Note(it.str("note") ?: "", it.str("admin_email"), it.str("created_at") ?: "") }
                NotesBlock(notes, note, { note = it }, act.busy) {
                    val text = note.trim()
                    if (text.isNotEmpty()) act.run(onDone = { note = ""; load.reload() }) { vm.repo.addCustomerNote(id, text) }
                }

                if (canEdit(vm)) {
                    Spacer(Modifier.height(16.dp))
                    if (status == "suspended") PrimaryButton(t("reactivate"), { act.run(onDone = { vm.bump() }) { vm.repo.setCustomerStatus(id, "active") } }, color = Sanad.Green)
                    else SecondaryButton(t("suspend"), { confirmSuspend = true }, color = Sanad.Red)
                }
            }
        }
    }
    if (confirmSuspend) Confirm(t("suspend") + "?", t("suspend"), {
        act.run(onDone = { vm.bump() }) { vm.repo.setCustomerStatus(id, "suspended") }
    }, { confirmSuspend = false })
}

// ================================================================== pricing

@Composable
fun AdminPricingTab(vm: AppVM) {
    val load = rememberLoad(vm.dataVersion) { Triple(vm.repo.pairs(), vm.repo.currentRates(), vm.repo.fees()) }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        LargeTitle(t("rates"), t("fees_limits"))
        LoadView(load) { (pairs, rates, fees) ->
            Scroll(bottomInset = false) {
                Banner(
                    if (isAr()) "لا تُخترع الأسعار: كل زوج يبقى بدون سعر حتى تُدخله أنت." else "Rates are never invented: each pair stays empty until you enter a rate.",
                    "info", Modifier.padding(bottom = 12.dp),
                )
                Group {
                    ListRow(t("currencies"), t("add_currency") + " · " + t("add_pair"), onClick = { vm.push(Screen.AdminCurrencies) })
                }
                SectionLabel(t("pairs"), Modifier.padding(top = 12.dp))
                if (pairs.isEmpty()) Empty(t("empty"))
                else Group {
                    pairs.forEachIndexed { i, p ->
                        if (i > 0) Divider()
                        val r = rates.firstOrNull { it.pair_id == p.id }
                        val f = fees.firstOrNull { it.pair_id == p.id }
                        val rateValue = r?.rate
                        val rateLine = if (rateValue == null) t("no_rate_yet")
                        else "1 ${p.from_code} = ${rateText(rateValue)} ${p.to_code} · " + dateText(r.effective_at)
                        val feeLine = if (f == null) t("no_fee_configured")
                        else t("fees") + ": " + rateText(f.fixed_fee) + " + " + rateText(f.percent_fee) + "%"
                        ListRow(
                            title = "${p.from_code} → ${p.to_code}",
                            subtitle = "$rateLine\n$feeLine",
                            trailing = {
                                when {
                                    !p.enabled -> Pill(t("disabled"), Sanad.Surface, Sanad.Secondary)
                                    r?.rate == null -> Pill(t("no_rate_yet"), Sanad.AmberSoft, Sanad.Amber)
                                    r?.stale == true -> Pill(t("stale"), Sanad.RedSoft, Sanad.Red)
                                    else -> Pill(t("active"), Sanad.GreenSoft, Sanad.Green)
                                }
                            },
                            onClick = { vm.push(Screen.AdminPair(p.id)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPairScreen(vm: AppVM, pairId: String) {
    val lang = LocalLang.current
    val load = rememberLoad(pairId, vm.dataVersion) {
        val pair = vm.repo.pairs().firstOrNull { it.id == pairId }
        Triple(pair, vm.repo.rates(pairId), vm.repo.fees().firstOrNull { it.pair_id == pairId })
    }
    val act = rememberAction()
    var rate by remember { mutableStateOf("") }
    var rateErr by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        LoadView(load) { (pair, history, fee) ->
            if (pair == null) { TopBar(t("rates"), onBack = { vm.pop() }); Empty(t("empty")); return@LoadView }
            TopBar("${pair.from_code} → ${pair.to_code}", onBack = { vm.pop() })
            Scroll {
                val cur = history.firstOrNull { it.enabled }
                Card {
                    Text(t("rate"), style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary)
                    BigNumber(if (cur == null) "—" else "1 ${pair.from_code} = ${rateText(cur.rate)} ${pair.to_code}", if (cur == null) Sanad.Secondary else Sanad.Text)
                    Text(
                        if (cur == null) t("no_rate_yet") else t("last_update") + ": " + dateText(cur.effective_at) + (cur.created_by_email?.let { " · $it" } ?: ""),
                        style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Group {
                    ToggleRow(t("enabled"), pair.enabled, { on ->
                        act.run(onDone = { vm.bump() }) { vm.repo.upsertPair(pair.from_code, pair.to_code, on) }
                    })
                }

                SectionLabel(t("new_rate"), Modifier.padding(top = 12.dp))
                Card {
                    Field(
                        t("rate_for").replace("%1", pair.from_code).replace("%2", pair.to_code), rate, { rate = it; rateErr = null },
                        kb = Kb.Decimal, hint = "0.00", error = rateErr,
                    )
                    PrimaryButton(t("save"), {
                        val v = parseAmount(rate)
                        if (v == null || v.signum() <= 0) rateErr = tr(lang, "invalid_rate")
                        else act.run(onDone = { rate = ""; vm.bump() }) { vm.repo.addRate(pairId, v.toPlainString()) }
                    }, loading = act.busy)
                }
                act.error?.let { Banner(it, "error", Modifier.padding(top = 8.dp)) }

                SectionLabel(t("fees_limits"), Modifier.padding(top = 12.dp))
                FeeEditor(vm, pairId, pair.from_code, fee)

                SectionLabel(t("rate_history"), Modifier.padding(top = 12.dp))
                if (history.isEmpty()) Card { Text(t("no_rate_yet"), color = Sanad.Secondary) }
                else Group {
                    history.forEachIndexed { i, h ->
                        if (i > 0) Divider()
                        Row(Modifier.fillMaxWidth().padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
                                Text(rateText(h.rate) + " ${pair.to_code}", style = MaterialTheme.typography.bodyLarge)
                                Text(dateText(h.effective_at) + (h.created_by_email?.let { " · " + tr(lang, "set_by") + " $it" } ?: ""),
                                    style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary)
                            }
                            androidx.compose.material3.Switch(
                                checked = h.enabled,
                                onCheckedChange = { on -> act.run(onDone = { vm.bump() }) { vm.repo.setRateEnabled(h.id, on) } },
                                modifier = Modifier.padding(end = 12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeeEditor(vm: AppVM, pairId: String, code: String, fee: Fee?) {
    val lang = LocalLang.current
    val key = fee?.updated_at ?: "none"
    var fixed by remember(key) { mutableStateOf(rateText(fee?.fixed_fee).takeIf { it != "—" } ?: "0") }
    var percent by remember(key) { mutableStateOf(rateText(fee?.percent_fee).takeIf { it != "—" } ?: "0") }
    var minFee by remember(key) { mutableStateOf(fee?.min_fee?.let(::rateText) ?: "") }
    var maxFee by remember(key) { mutableStateOf(fee?.max_fee?.let(::rateText) ?: "") }
    var minAmt by remember(key) { mutableStateOf(fee?.min_amount?.let(::rateText) ?: "") }
    var maxAmt by remember(key) { mutableStateOf(fee?.max_amount?.let(::rateText) ?: "") }
    var enabled by remember(key) { mutableStateOf(fee?.enabled ?: true) }
    var saved by remember { mutableStateOf(false) }
    val act = rememberAction()
    Card {
        if (fee == null) Banner(t("no_fee_configured"), "warn", Modifier.padding(bottom = 8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Field(t("fixed_fee"), fixed, { fixed = it; saved = false }, Modifier.weight(1f), kb = Kb.Decimal, prefix = code)
            Field(t("percent_fee"), percent, { percent = it; saved = false }, Modifier.weight(1f), kb = Kb.Decimal)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Field(t("min_fee"), minFee, { minFee = it; saved = false }, Modifier.weight(1f), kb = Kb.Decimal, hint = t("optional"))
            Field(t("max_fee"), maxFee, { maxFee = it; saved = false }, Modifier.weight(1f), kb = Kb.Decimal, hint = t("optional"))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Field(t("min_amount"), minAmt, { minAmt = it; saved = false }, Modifier.weight(1f), kb = Kb.Decimal, hint = t("optional"))
            Field(t("max_amount"), maxAmt, { maxAmt = it; saved = false }, Modifier.weight(1f), kb = Kb.Decimal, hint = t("optional"))
        }
        ToggleRow(t("enabled"), enabled, { enabled = it; saved = false })
        fee?.updated_by_email?.let {
            Text(t("set_by") + " $it · " + dateText(fee.updated_at), style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary, modifier = Modifier.padding(bottom = 8.dp))
        }
        act.error?.let { Banner(it, "error", Modifier.padding(bottom = 8.dp)) }
        if (saved) Banner(t("saved"), "ok", Modifier.padding(bottom = 8.dp))
        PrimaryButton(t("save"), {
            val body = try {
                jsonOf(
                    "pair_id" to pairId,
                    "fixed_fee" to (numOrNull(fixed) ?: "0"), "percent_fee" to (numOrNull(percent) ?: "0"),
                    "min_fee" to numOrNull(minFee), "max_fee" to numOrNull(maxFee),
                    "min_amount" to numOrNull(minAmt), "max_amount" to numOrNull(maxAmt),
                    "enabled" to enabled,
                )
            } catch (e: IllegalArgumentException) { act.error = tr(lang, "q_invalid_amount"); null }
            if (body != null) act.run(onDone = { saved = true; vm.bump() }) { vm.repo.upsertFee(body) }
        }, loading = act.busy)
    }
}

@Composable
fun AdminCurrenciesScreen(vm: AppVM) {
    val lang = LocalLang.current
    val load = rememberLoad(vm.dataVersion) { vm.repo.currencies() to vm.repo.pairs() }
    var editing by remember { mutableStateOf<Currency?>(null) }
    var adding by remember { mutableStateOf(false) }
    var pairFrom by remember { mutableStateOf<String?>(null) }
    var pairTo by remember { mutableStateOf<String?>("SDG") }
    var pick by remember { mutableStateOf<String?>(null) }
    val act = rememberAction()
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("currencies"), onBack = { vm.pop() }) { if (canEdit(vm)) AddButton { adding = true } }
        LoadView(load) { (list, pairs) ->
            Scroll {
                Group {
                    list.forEachIndexed { i, c ->
                        if (i > 0) Divider()
                        ListRow(
                            c.code + (c.symbol?.let { " ($it)" } ?: ""),
                            loc(c.name_ar, c.name_en) + " · " + tr(lang, "decimals") + ": " + c.decimals,
                            trailing = { if (c.enabled) Pill(t("enabled"), Sanad.GreenSoft, Sanad.Green) else Pill(t("disabled"), Sanad.Surface, Sanad.Secondary) },
                            onClick = if (canEdit(vm)) ({ editing = c }) else null,
                        )
                    }
                }
                if (canEdit(vm)) {
                    SectionLabel(t("add_pair"), Modifier.padding(top = 16.dp))
                    Card {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SelectField(t("from"), pairFrom, { pick = "from" }, Modifier.weight(1f))
                            SelectField(t("to"), pairTo, { pick = "to" }, Modifier.weight(1f))
                        }
                        val f = pairFrom; val to = pairTo
                        val exists = pairs.any { it.from_code == f && it.to_code == to }
                        if (exists) Text(if (isAr()) "هذا الزوج موجود مسبقًا" else "This pair already exists", style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary)
                        Spacer(Modifier.height(8.dp))
                        PrimaryButton(t("add_pair"), {
                            if (f != null && to != null) act.run(onDone = { pairFrom = null; vm.bump() }) { vm.repo.upsertPair(f, to, true) }
                        }, enabled = f != null && to != null && f != to && !exists, loading = act.busy)
                        act.error?.let { Banner(it, "error", Modifier.padding(top = 8.dp)) }
                    }
                }
            }
            pick?.let { which ->
                PickerSheet(
                    title = t("select_currency"), items = list,
                    label = { it.code }, sub = { loc(it.name_ar, it.name_en) },
                    selected = { it.code == (if (which == "from") pairFrom else pairTo) },
                    onPick = { if (which == "from") pairFrom = it.code else pairTo = it.code },
                    onDismiss = { pick = null },
                )
            }
        }
    }
    if (adding || editing != null) CurrencyDialog(vm, editing) { adding = false; editing = null }
}

@Composable
private fun CurrencyDialog(vm: AppVM, c: Currency?, onClose: () -> Unit) {
    var code by remember { mutableStateOf(c?.code ?: "") }
    var nameAr by remember { mutableStateOf(c?.name_ar ?: "") }
    var nameEn by remember { mutableStateOf(c?.name_en ?: "") }
    var symbol by remember { mutableStateOf(c?.symbol ?: "") }
    var decimals by remember { mutableStateOf((c?.decimals ?: 2).toString()) }
    var sort by remember { mutableStateOf((c?.sort ?: 100).toString()) }
    var enabled by remember { mutableStateOf(c?.enabled ?: true) }
    val act = rememberAction()
    val valid = Regex("^[A-Za-z]{3}$").matches(code.trim()) && nameAr.isNotBlank() && nameEn.isNotBlank()
    EditorDialog(if (c == null) t("add_currency") else c.code, act.busy, act.error, onSave = {
        if (valid) act.run(onDone = { vm.bump(); vm.reloadReference(); onClose() }) {
            vm.repo.upsertCurrency(jsonOf(
                "code" to code.trim().uppercase(), "name_ar" to nameAr.trim(), "name_en" to nameEn.trim(), "symbol" to symbol.trim(),
                "decimals" to (digitsOnly(decimals).toIntOrNull() ?: 2).coerceIn(0, 6), "sort" to (digitsOnly(sort).toIntOrNull() ?: 100), "enabled" to enabled,
            ))
        }
    }, onDismiss = onClose) {
        Field(t("code"), code, { code = it.take(3).uppercase() }, enabled = c == null, hint = "USD")
        Field(t("name_ar"), nameAr, { nameAr = it })
        Field(t("name_en"), nameEn, { nameEn = it })
        Field(t("symbol"), symbol, { symbol = it }, hint = t("optional"))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Field(t("decimals"), decimals, { decimals = it }, Modifier.weight(1f), kb = Kb.Number)
            Field(t("sort"), sort, { sort = it }, Modifier.weight(1f), kb = Kb.Number)
        }
        ToggleRow(t("enabled"), enabled, { enabled = it })
    }
}

// ================================================================== more

@Composable
fun AdminMoreTab(vm: AppVM) {
    var confirmOut by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        LargeTitle(t("tab_more"), roleLabel(vm.role))
        Scroll(bottomInset = false) {
            Group {
                ListRow(t("currencies"), onClick = { vm.push(Screen.AdminCurrencies) })
                Divider()
                ListRow(t("sudan_directory"), onClick = { vm.push(Screen.AdminDirectory) })
                Divider()
                ListRow(t("countries"), onClick = { vm.push(Screen.AdminCountries) })
                Divider()
                ListRow(t("app_settings"), onClick = { vm.push(Screen.AdminSettings) })
                Divider()
                ListRow(t("admins"), onClick = { vm.push(Screen.AdminAdmins) })
                Divider()
                ListRow(t("audit_log"), onClick = { vm.push(Screen.AdminAudit) })
            }
            Spacer(Modifier.height(12.dp))
            Group {
                ListRow(t("customer_view"), if (isAr()) "جرّب التطبيق كما يراه العميل" else "Try the app as a customer sees it",
                    onClick = { vm.adminMode = false; vm.tab = 0 })
            }
            SectionLabel(t("language"), Modifier.padding(top = 12.dp))
            Segmented(listOf("ar" to "العربية", "en" to "English"), vm.lang, { vm.setLanguage(it) })
            Spacer(Modifier.height(12.dp))
            Group { ListRow(t("sign_out"), onClick = { confirmOut = true }) }
            Spacer(Modifier.height(12.dp))
            Text(t("version") + " 1.0", style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary,
                modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
    if (confirmOut) Confirm(t("sign_out") + "?", t("sign_out"), { vm.signOut() }, { confirmOut = false })
}

// ================================================================== directory

@Composable
fun AdminDirectoryScreen(vm: AppVM) {
    val load = rememberLoad(vm.dataVersion) { vm.repo.institutions() to vm.repo.fields() }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("sudan_directory"), onBack = { vm.pop() }) { if (canEdit(vm)) AddButton { vm.push(Screen.AdminInstitution(null)) } }
        LoadView(load) { (insts, fields) ->
            Scroll {
                if (insts.isEmpty()) Empty(t("empty"))
                else Group {
                    insts.forEachIndexed { i, inst ->
                        if (i > 0) Divider()
                        ListRow(
                            loc(inst.name_ar, inst.name_en),
                            t(inst.kind) + " · " + t("fields") + ": " + fields.count { it.institution_id == inst.id },
                            trailing = { if (!inst.enabled) Pill(t("disabled"), Sanad.Surface, Sanad.Secondary) },
                            onClick = { vm.push(Screen.AdminInstitution(inst.id)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminInstitutionScreen(vm: AppVM, id: String?) {
    val load = rememberLoad(id, vm.dataVersion) {
        val inst = if (id == null) null else vm.repo.institutions().firstOrNull { it.id == id }
        inst to (if (id == null) emptyList() else vm.repo.fields().filter { it.institution_id == id })
    }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(if (id == null) t("add_institution") else t("institution"), onBack = { vm.pop() })
        LoadView(load) { (inst, fields) ->
            InstitutionForm(vm, id, inst, fields)
        }
    }
}

@Composable
private fun InstitutionForm(vm: AppVM, id: String?, inst: app.rork.p2dsiheyji1b9by4wsgetk.data.Institution?, fields: List<InstField>) {
    var nameAr by remember { mutableStateOf(inst?.name_ar ?: "") }
    var nameEn by remember { mutableStateOf(inst?.name_en ?: "") }
    var kind by remember { mutableStateOf(inst?.kind ?: "bank") }
    var types by remember { mutableStateOf(inst?.account_types?.joinToString(", ") ?: "current, savings") }
    var sort by remember { mutableStateOf((inst?.sort ?: 100).toString()) }
    var enabled by remember { mutableStateOf(inst?.enabled ?: true) }
    var editField by remember { mutableStateOf<InstField?>(null) }
    var addField by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<InstField?>(null) }
    var saved by remember { mutableStateOf(false) }
    val act = rememberAction()
    val edit = canEdit(vm)
    Scroll {
        Card {
            Field(t("name_ar"), nameAr, { nameAr = it; saved = false }, enabled = edit)
            Field(t("name_en"), nameEn, { nameEn = it; saved = false }, enabled = edit)
            Text(t("kind"), style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary, modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 6.dp))
            Segmented(listOf("bank" to t("bank"), "wallet" to t("wallet"), "other" to t("other")), kind, { if (edit) { kind = it; saved = false } })
            Field(t("account_types_csv"), types, { types = it; saved = false }, enabled = edit, hint = "current, savings")
            Field(t("sort"), sort, { sort = it; saved = false }, kb = Kb.Number, enabled = edit)
        }
        Spacer(Modifier.height(8.dp))
        Group { ToggleRow(t("enabled"), enabled, { if (edit) { enabled = it; saved = false } }) }
        act.error?.let { Banner(it, "error", Modifier.padding(top = 8.dp)) }
        if (saved) Banner(t("saved"), "ok", Modifier.padding(top = 8.dp))
        if (edit) {
            Spacer(Modifier.height(12.dp))
            PrimaryButton(t("save"), {
                act.run(onDone = { vm.bump(); if (id == null) vm.pop() else saved = true }) {
                    vm.repo.upsertInstitution(jsonOf(
                        "id" to id, "country_code" to "SD", "name_ar" to nameAr.trim(), "name_en" to nameEn.trim(), "kind" to kind,
                        "account_types" to types.split(',', '،').map { it.trim().lowercase() }.filter { it.isNotEmpty() },
                        "sort" to (digitsOnly(sort).toIntOrNull() ?: 100), "enabled" to enabled,
                    ))
                }
            }, enabled = nameAr.isNotBlank() && nameEn.isNotBlank(), loading = act.busy)
        }

        if (id != null) {
            Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                SectionLabel(t("fields"), Modifier.weight(1f))
                if (edit) TextButton(onClick = { addField = true }) { Text(t("add_field"), color = Sanad.Blue) }
            }
            Banner(t("demo_warning"), "warn", Modifier.padding(bottom = 8.dp))
            if (fields.isEmpty()) Card { Text(t("empty"), color = Sanad.Secondary) }
            else Group {
                fields.forEachIndexed { i, f ->
                    if (i > 0) Divider()
                    ListRow(
                        loc(f.label_ar, f.label_en),
                        listOfNotNull(
                            f.field_key, if (f.required) t("required") else t("optional"),
                            f.pattern, f.min_length?.let { "≥$it" }, f.max_length?.let { "≤$it" },
                        ).joinToString(" · "),
                        onClick = if (edit) ({ editField = f }) else null,
                    )
                }
            }
        }
    }
    if (id != null && (addField || editField != null)) FieldDialog(vm, id, editField, onDelete = { deleting = it; editField = null }) { addField = false; editField = null }
    deleting?.let { f ->
        Confirm(t("delete") + " " + loc(f.label_ar, f.label_en) + "?", t("delete"), {
            act.run(onDone = { vm.bump() }) { vm.repo.deleteField(f.id) }
        }, { deleting = null })
    }
}

@Composable
private fun FieldDialog(vm: AppVM, institutionId: String, f: InstField?, onDelete: (InstField) -> Unit, onClose: () -> Unit) {
    var key by remember { mutableStateOf(f?.field_key ?: "") }
    var labelAr by remember { mutableStateOf(f?.label_ar ?: "") }
    var labelEn by remember { mutableStateOf(f?.label_en ?: "") }
    var required by remember { mutableStateOf(f?.required ?: true) }
    var pattern by remember { mutableStateOf(f?.pattern ?: "") }
    var minL by remember { mutableStateOf(f?.min_length?.toString() ?: "") }
    var maxL by remember { mutableStateOf(f?.max_length?.toString() ?: "") }
    var keyboard by remember { mutableStateOf(f?.keyboard ?: "text") }
    var sort by remember { mutableStateOf((f?.sort ?: 100).toString()) }
    val act = rememberAction()
    val valid = Regex("^[a-z][a-z0-9_]{1,40}$").matches(key.trim()) && labelAr.isNotBlank() && labelEn.isNotBlank()
    EditorDialog(
        if (f == null) t("add_field") else loc(f.label_ar, f.label_en), act.busy, act.error,
        onSave = {
            if (valid) act.run(onDone = { vm.bump(); onClose() }) {
                vm.repo.upsertField(jsonOf(
                    "id" to f?.id, "institution_id" to institutionId, "field_key" to key.trim(),
                    "label_ar" to labelAr.trim(), "label_en" to labelEn.trim(), "required" to required,
                    "pattern" to pattern.trim(), "min_length" to digitsOnly(minL).toIntOrNull(), "max_length" to digitsOnly(maxL).toIntOrNull(),
                    "keyboard" to keyboard, "sort" to (digitsOnly(sort).toIntOrNull() ?: 100),
                ))
            }
        },
        onDismiss = onClose,
        extra = f?.let { field -> { TextButton(onClick = { onDelete(field) }) { Text(t("delete"), color = Sanad.Red) } } },
    ) {
        Field(t("field_key"), key, { key = it.lowercase().filter { c -> c.isLetterOrDigit() || c == '_' } }, enabled = f == null, hint = "account_number")
        Field(t("name_ar"), labelAr, { labelAr = it })
        Field(t("name_en"), labelEn, { labelEn = it })
        ToggleRow(t("required"), required, { required = it })
        Field(t("pattern"), pattern, { pattern = it }, hint = "^[0-9]+$")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Field(t("min_length"), minL, { minL = it }, Modifier.weight(1f), kb = Kb.Number)
            Field(t("max_length"), maxL, { maxL = it }, Modifier.weight(1f), kb = Kb.Number)
        }
        Text(t("keyboard"), style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary, modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 6.dp))
        Segmented(listOf("text" to "Aa", "number" to "123", "phone" to "+249"), keyboard, { keyboard = it })
        Field(t("sort"), sort, { sort = it }, kb = Kb.Number)
    }
}

// ================================================================== countries

@Composable
fun AdminCountriesScreen(vm: AppVM) {
    val load = rememberLoad(vm.dataVersion) { vm.repo.countries() }
    var search by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Country?>(null) }
    var adding by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("countries"), onBack = { vm.pop() }) { if (canEdit(vm)) AddButton { adding = true } }
        LoadView(load) { list ->
            Scroll {
                SearchBox(search, { search = it }, t("search"))
                val q = search.trim()
                val shown = list.filter { q.isEmpty() || it.name_ar.contains(q, true) || it.name_en.contains(q, true) || it.code.contains(q, true) || it.dial_code.contains(q) }
                Group {
                    shown.forEachIndexed { i, c ->
                        if (i > 0) Divider()
                        ListRow(
                            loc(c.name_ar, c.name_en),
                            c.code + " · " + c.dial_code + (c.currency_code?.let { " · $it" } ?: "") + " · " + c.region,
                            leading = { Text(c.flag ?: "🏳️", fontSize = 22.sp) },
                            trailing = { if (!c.enabled) Pill(t("disabled"), Sanad.Surface, Sanad.Secondary) },
                            onClick = if (canEdit(vm)) ({ editing = c }) else null,
                        )
                    }
                }
            }
        }
    }
    if (adding || editing != null) CountryDialog(vm, editing) { adding = false; editing = null }
}

@Composable
private fun CountryDialog(vm: AppVM, c: Country?, onClose: () -> Unit) {
    var code by remember { mutableStateOf(c?.code ?: "") }
    var nameAr by remember { mutableStateOf(c?.name_ar ?: "") }
    var nameEn by remember { mutableStateOf(c?.name_en ?: "") }
    var dial by remember { mutableStateOf(c?.dial_code ?: "+") }
    var currency by remember { mutableStateOf(c?.currency_code ?: "") }
    var region by remember { mutableStateOf(c?.region ?: "other") }
    var flag by remember { mutableStateOf(c?.flag ?: "") }
    var sort by remember { mutableStateOf((c?.sort ?: 100).toString()) }
    var enabled by remember { mutableStateOf(c?.enabled ?: true) }
    val act = rememberAction()
    val valid = Regex("^[A-Za-z]{2}$").matches(code.trim()) && nameAr.isNotBlank() && nameEn.isNotBlank() && Regex("^\\+[0-9]{1,4}$").matches(dial.trim())
    EditorDialog(if (c == null) t("add_country") else loc(c.name_ar, c.name_en), act.busy, act.error, onSave = {
        if (valid) act.run(onDone = { vm.bump(); vm.reloadReference(); onClose() }) {
            vm.repo.upsertCountry(jsonOf(
                "code" to code.trim().uppercase(), "name_ar" to nameAr.trim(), "name_en" to nameEn.trim(), "dial_code" to dial.trim(),
                "currency_code" to currency.trim().uppercase(), "region" to region.trim().ifBlank { "other" }, "flag" to flag.trim(),
                "sort" to (digitsOnly(sort).toIntOrNull() ?: 100), "enabled" to enabled,
            ))
        }
    }, onDismiss = onClose) {
        Field(t("code"), code, { code = it.take(2).uppercase() }, enabled = c == null, hint = "SD")
        Field(t("name_ar"), nameAr, { nameAr = it })
        Field(t("name_en"), nameEn, { nameEn = it })
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Field(t("dial_code"), dial, { dial = it }, Modifier.weight(1f), kb = Kb.Phone)
            Field(t("currency"), currency, { currency = it.take(3).uppercase() }, Modifier.weight(1f), hint = "USD")
        }
        Text(t("region"), style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary, modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 6.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("gulf", "arab", "africa", "europe", "americas", "asia", "other").forEach { r -> Chip(r, region == r) { region = r } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Field(t("flag"), flag, { flag = it }, Modifier.weight(1f))
            Field(t("sort"), sort, { sort = it }, Modifier.weight(1f), kb = Kb.Number)
        }
        ToggleRow(t("enabled"), enabled, { enabled = it })
    }
}

// ================================================================== settings

@Composable
fun AdminSettingsScreen(vm: AppVM) {
    val load = rememberLoad(vm.dataVersion) { vm.repo.settings() }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("app_settings"), onBack = { vm.pop() })
        LoadView(load) { s ->
            val act = rememberAction()
            var company by remember { mutableStateOf(s.company_name) }
            var whatsapp by remember { mutableStateOf(s.whatsapp ?: "") }
            var email by remember { mutableStateOf(s.support_email ?: "") }
            var phone by remember { mutableStateOf(s.phone ?: "") }
            var address by remember { mutableStateOf(s.address ?: "") }
            var defLang by remember { mutableStateOf(s.default_language) }
            var maint by remember { mutableStateOf(s.maintenance_mode) }
            var maintAr by remember { mutableStateOf(s.maintenance_message_ar ?: "") }
            var maintEn by remember { mutableStateOf(s.maintenance_message_en ?: "") }
            var notif by remember { mutableStateOf(s.notifications_enabled) }
            var stale by remember { mutableStateOf(s.stale_rate_hours.toString()) }
            var saved by remember { mutableStateOf(false) }
            val edit = canEdit(vm)
            Scroll {
                SectionLabel(t("contact"))
                Card {
                    Field(t("company_name"), company, { company = it; saved = false }, enabled = edit)
                    Field(t("whatsapp"), whatsapp, { whatsapp = it; saved = false }, kb = Kb.Phone, hint = "+971…", enabled = edit)
                    Field(t("support_phone"), phone, { phone = it; saved = false }, kb = Kb.Phone, hint = "+971…", enabled = edit)
                    Field(t("support_email"), email, { email = it; saved = false }, kb = Kb.Email, enabled = edit,
                        error = if (email.isNotBlank() && !validEmail(email)) t("invalid_email") else null)
                    Field(t("address"), address, { address = it; saved = false }, singleLine = false, enabled = edit)
                }
                SectionLabel(t("language"), Modifier.padding(top = 12.dp))
                Segmented(listOf("ar" to "العربية", "en" to "English"), defLang, { if (edit) { defLang = it; saved = false } })
                SectionLabel(t("maintenance"), Modifier.padding(top = 12.dp))
                Card(padding = 4.dp) {
                    ToggleRow(t("maintenance"), maint, { if (edit) { maint = it; saved = false } })
                    ToggleRow(t("notifications"), notif, { if (edit) { notif = it; saved = false } })
                }
                if (maint) {
                    Field(t("maintenance_ar"), maintAr, { maintAr = it; saved = false }, singleLine = false, enabled = edit)
                    Field(t("maintenance_en"), maintEn, { maintEn = it; saved = false }, singleLine = false, enabled = edit)
                }
                Field(t("stale_hours"), stale, { stale = it; saved = false }, kb = Kb.Number, enabled = edit)
                act.error?.let { Banner(it, "error", Modifier.padding(top = 8.dp)) }
                if (saved) Banner(t("saved"), "ok", Modifier.padding(top = 8.dp))
                if (edit) {
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(t("save"), {
                        act.run(onDone = { saved = true; vm.reloadReference() }) {
                            vm.repo.updateSettings(jsonOf(
                                "company_name" to company.trim(), "whatsapp" to whatsapp.trim(), "support_email" to email.trim(),
                                "phone" to phone.trim(), "address" to address.trim(), "default_language" to defLang,
                                "maintenance_mode" to maint, "maintenance_message_ar" to maintAr.trim(), "maintenance_message_en" to maintEn.trim(),
                                "notifications_enabled" to notif, "stale_rate_hours" to (digitsOnly(stale).toIntOrNull() ?: 24).coerceIn(1, 720),
                            ))
                        }
                    }, enabled = email.isBlank() || validEmail(email), loading = act.busy)
                }
            }
        }
    }
}

// ================================================================== admins

@Composable
fun AdminAdminsScreen(vm: AppVM) {
    val lang = LocalLang.current
    val load = rememberLoad(vm.dataVersion) { vm.repo.admins() }
    val act = rememberAction()
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("support") }
    var editing by remember { mutableStateOf<AdminUser?>(null) }
    val superAdmin = vm.role == "super_admin"
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("admins"), onBack = { vm.pop() })
        LoadView(load) { list ->
            Scroll {
                Group {
                    list.forEachIndexed { i, a ->
                        if (i > 0) Divider()
                        val me = a.user_id == vm.uid
                        ListRow(
                            a.email + if (me) " (" + tr(lang, "you") + ")" else "",
                            if (a.active) null else tr(lang, "disabled"),
                            trailing = { Pill(roleLabel(a.role), if (a.role == "super_admin") Sanad.BlueSoft else Sanad.Surface, if (a.role == "super_admin") Sanad.Blue else Sanad.Text) },
                            onClick = if (superAdmin && !me) ({ editing = a }) else null,
                        )
                    }
                }
                if (superAdmin) {
                    SectionLabel(t("add_admin"), Modifier.padding(top = 16.dp))
                    Card {
                        Field(t("email"), email, { email = it }, kb = Kb.Email, hint = t("admin_email_hint"))
                        Text(t("role"), style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary, modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 6.dp))
                        Segmented(listOf("super_admin" to t("super_admin"), "admin" to t("admin"), "support" to t("support_role")), role, { role = it })
                        Spacer(Modifier.height(10.dp))
                        PrimaryButton(t("add_admin"), {
                            act.run(onDone = { email = ""; vm.bump() }) { vm.repo.setAdmin(email.trim().lowercase(), role) }
                        }, enabled = validEmail(email), loading = act.busy)
                    }
                } else Banner(t("reveal_note"), "info", Modifier.padding(top = 12.dp))
                act.error?.let { Banner(it, "error", Modifier.padding(top = 8.dp)) }
            }
        }
    }
    editing?.let { a ->
        var r by remember(a.user_id) { mutableStateOf(a.role) }
        EditorDialog(a.email, act.busy, act.error, onSave = {
            act.run(onDone = { editing = null; vm.bump() }) { vm.repo.setAdmin(a.email, r) }
        }, onDismiss = { editing = null }, extra = {
            TextButton(onClick = { act.run(onDone = { editing = null; vm.bump() }) { vm.repo.setAdmin(a.email, "none") } }) { Text(t("remove"), color = Sanad.Red) }
        }) {
            Segmented(listOf("super_admin" to t("super_admin"), "admin" to t("admin"), "support" to t("support_role")), r, { r = it })
        }
    }
}

// ================================================================== audit

@Composable
fun AdminAuditScreen(vm: AppVM) {
    val load = rememberLoad(vm.dataVersion) { vm.repo.audit() }
    Column(Modifier.fillMaxSize().background(Sanad.Canvas)) {
        TopBar(t("audit_log"), onBack = { vm.pop() })
        LoadView(load) { list ->
            Scroll {
                if (list.isEmpty()) Empty(t("empty"))
                else Group {
                    list.forEachIndexed { i, e ->
                        if (i > 0) Divider()
                        val details = (e.details as? JsonObject)?.entries
                            ?.filter { it.value !is JsonObject && it.value !is JsonArray }
                            ?.joinToString(", ") { (k, v) -> k + "=" + ((v as? JsonPrimitive)?.content ?: "") }
                            ?.takeIf { it.isNotBlank() }
                        ListRow(
                            e.action.replace('_', ' ') + " · " + e.entity,
                            listOfNotNull(dateText(e.created_at) + (e.admin_email?.let { " · $it" } ?: ""), details?.take(160)).joinToString("\n"),
                        )
                    }
                }
            }
        }
    }
}
