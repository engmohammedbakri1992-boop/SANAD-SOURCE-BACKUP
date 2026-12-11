package app.rork.p2dsiheyji1b9by4wsgetk.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.p2dsiheyji1b9by4wsgetk.R
import app.rork.p2dsiheyji1b9by4wsgetk.data.ApiException
import app.rork.p2dsiheyji1b9by4wsgetk.data.Country
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.LocalLang
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.isAr
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.t
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.tr
import app.rork.p2dsiheyji1b9by4wsgetk.ui.theme.Sanad
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

// ------------------------------------------------------------------ formatting

fun money(v: String?, decimals: Int = 2): String {
    val d = v?.toBigDecimalOrNull() ?: return "—"
    val pattern = if (decimals <= 0) "#,##0" else "#,##0." + "0".repeat(decimals)
    return DecimalFormat(pattern, DecimalFormatSymbols(Locale.US)).format(d.setScale(decimals, RoundingMode.HALF_UP))
}

fun rateText(v: String?): String {
    val d = v?.toBigDecimalOrNull() ?: return "—"
    return d.stripTrailingZeros().let { if (it.scale() < 0) it.setScale(0) else it }.toPlainString()
}

fun dateText(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    return iso.replace('T', ' ').take(16)
}

fun parseAmount(input: String): BigDecimal? =
    input.replace(",", "").replace("٫", ".").trim().let { s ->
        val latin = s.map { c -> if (c in '٠'..'٩') ('0' + (c - '٠')) else c }.joinToString("")
        latin.toBigDecimalOrNull()
    }

/** Turns server error codes into a sentence in the current language. */
fun errorMessage(lang: String, e: Throwable): String {
    val m = e.message ?: ""
    if (e !is ApiException) return tr(lang, "error_network")
    return when {
        m.contains("not_authorized") || m.contains("role_not_allowed") || e.status == 403 -> tr(lang, "not_authorized")
        m.contains("Invalid login credentials") -> tr(lang, "invalid_credentials")
        m.contains("already registered") || m.contains("already been registered") -> tr(lang, "user_exists")
        m.contains("Password", ignoreCase = true) && (m.contains("weak", true) || m.contains("characters", true) || m.contains("pwned", true)) -> tr(lang, "weak_password")
        m.startsWith("quote_") -> tr(lang, "q_" + m.removePrefix("quote_")).replace("%1", "")
        m.contains("registration_incomplete") -> tr(lang, "complete_reg_first")
        m.contains("account_suspended") -> tr(lang, "suspended")
        m.contains("daily_limit_reached") -> if (lang == "ar") "وصلت إلى الحد اليومي للاستفسارات" else "You reached today's inquiry limit"
        m.startsWith("field_required:") -> (if (lang == "ar") "حقل مطلوب: " else "Required field: ") + m.substringAfter(':')
        m.startsWith("field_invalid:") || m.startsWith("field_too_short:") || m.startsWith("field_too_long:") ->
            (if (lang == "ar") "قيمة غير صحيحة: " else "Invalid value: ") + m.substringAfter(':')
        m.contains("forbidden_field") -> if (lang == "ar") "لا يُسمح بحقول الرموز السرية" else "Secret fields are not allowed"
        m.contains("user_not_found") -> if (lang == "ar") "لا يوجد حساب بهذا البريد" else "No account with this email"
        m.contains("cannot_change_self") -> if (lang == "ar") "لا يمكنك تغيير صلاحيتك" else "You cannot change your own role"
        m.contains("min_above_max") -> if (lang == "ar") "الحد الأدنى أكبر من الأقصى" else "Minimum is above maximum"
        m.contains("invalid_rate") -> tr(lang, "invalid_rate")
        m.contains("cannot_cancel") -> if (lang == "ar") "لا يمكن إلغاء هذا الطلب الآن" else "This inquiry can no longer be cancelled"
        m.contains("duplicate key") -> if (lang == "ar") "موجود مسبقًا" else "Already exists"
        m.contains("violates check constraint") -> if (lang == "ar") "تحقق من صحة البيانات المدخلة" else "Please check the values you entered"
        else -> tr(lang, "error_generic")
    }
}

// ------------------------------------------------------------------ brand

@Composable
fun SanadLogo(size: Dp = 56.dp) {
    Image(
        painter = painterResource(R.drawable.sanad_logo),
        contentDescription = "Sanad",
        modifier = Modifier.size(size).clip(RoundedCornerShape(size * 0.24f)),
    )
}

// ------------------------------------------------------------------ layout

@Composable
fun TopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().background(Sanad.Canvas).statusBarsPadding().height(56.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, t("back"), tint = Sanad.Text) }
        } else Spacer(Modifier.width(12.dp))
        Text(
            title, style = MaterialTheme.typography.titleLarge, color = Sanad.Text,
            modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        actions()
    }
}

@Composable
fun LargeTitle(title: String, subtitle: String? = null) {
    Column(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 8.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Sanad.Secondary)
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(Locale.getDefault()), style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary,
        modifier = modifier.padding(start = 4.dp, bottom = 8.dp, top = 8.dp), letterSpacing = 0.4.sp,
    )
}

@Composable
fun Card(modifier: Modifier = Modifier, padding: Dp = 16.dp, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    Column(
        modifier
            .fillMaxWidth()
            .scale(if (pressed) 0.985f else 1f)
            .clip(RoundedCornerShape(Sanad.Radius))
            .background(Sanad.Surface)
            .then(if (onClick != null) Modifier.clickable(interactionSource = src, indication = null, onClick = onClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

@Composable
fun ListRow(
    title: String,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) { leading(); Spacer(Modifier.width(12.dp)) }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = Sanad.Text, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary, maxLines = 2)
        }
        if (trailing != null) { Spacer(Modifier.width(8.dp)); trailing() }
        if (onClick != null) Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Sanad.Secondary, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun Group(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(Sanad.Radius)).background(Sanad.Surface), content = content)
}

@Composable
fun Divider() = HorizontalDivider(color = Sanad.Line, thickness = 1.dp, modifier = Modifier.padding(start = 16.dp))

@Composable
fun KeyValue(label: String, value: String, strong: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Sanad.Secondary, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Text(
            value, style = if (strong) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = Sanad.Text, textAlign = TextAlign.End, modifier = Modifier.weight(1.3f),
        )
    }
}

// ------------------------------------------------------------------ inputs

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, loading: Boolean = false, color: Color = Sanad.Blue) {
    val haptic = LocalHapticFeedback.current
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val bg by animateColorAsState(if (enabled) color else Sanad.Line, label = "btn")
    Box(
        modifier.fillMaxWidth().height(54.dp).scale(if (pressed) 0.98f else 1f)
            .clip(RoundedCornerShape(Sanad.Radius)).background(bg)
            .clickable(interactionSource = src, indication = null, enabled = enabled && !loading) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress); onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (loading) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
        else Text(text, style = MaterialTheme.typography.labelLarge, color = if (enabled) Color.White else Sanad.Secondary)
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = Sanad.Blue, enabled: Boolean = true) {
    Box(
        modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(Sanad.Radius))
            .border(BorderStroke(1.dp, Sanad.Line), RoundedCornerShape(Sanad.Radius))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = if (enabled) color else Sanad.Secondary) }
}

enum class Kb { Text, Number, Decimal, Phone, Email, Password }

@Composable
fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    kb: Kb = Kb.Text,
    hint: String? = null,
    error: String? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    prefix: String? = null,
) {
    Column(modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
        OutlinedTextField(
            value = value, onValueChange = onChange, enabled = enabled, singleLine = singleLine,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            placeholder = hint?.let { { Text(it, color = Sanad.Secondary.copy(alpha = 0.7f)) } },
            prefix = prefix?.let { { Text("$it ", color = Sanad.Secondary) } },
            isError = error != null,
            shape = RoundedCornerShape(Sanad.Radius),
            visualTransformation = if (kb == Kb.Password) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = when (kb) {
                    Kb.Number -> KeyboardType.Number
                    Kb.Decimal -> KeyboardType.Decimal
                    Kb.Phone -> KeyboardType.Phone
                    Kb.Email -> KeyboardType.Email
                    Kb.Password -> KeyboardType.Password
                    Kb.Text -> KeyboardType.Text
                },
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Sanad.Blue, unfocusedBorderColor = Sanad.Line,
                focusedContainerColor = Sanad.Canvas, unfocusedContainerColor = Sanad.Canvas,
                disabledContainerColor = Sanad.Surface, disabledBorderColor = Sanad.Line,
            ),
        )
        if (error != null) Text(error, color = Sanad.Red, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
    }
}

@Composable
fun SelectField(label: String, value: String?, onClick: () -> Unit, modifier: Modifier = Modifier, error: String? = null) {
    Column(modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Sanad.Secondary, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
        Row(
            Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(Sanad.Radius))
                .border(1.dp, if (error != null) Sanad.Red else Sanad.Line, RoundedCornerShape(Sanad.Radius))
                .clickable(onClick = onClick).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(value ?: t("select"), color = if (value == null) Sanad.Secondary else Sanad.Text, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Icon(Icons.Outlined.ExpandMore, null, tint = Sanad.Secondary)
        }
        if (error != null) Text(error, color = Sanad.Red, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
    }
}

@Composable
fun Segmented(options: List<kotlin.Pair<String, String>>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Sanad.Surface).padding(4.dp)) {
        options.forEach { (key, label) ->
            val sel = key == selected
            Box(
                Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(9.dp))
                    .background(if (sel) Sanad.Canvas else Color.Transparent)
                    .clickable { onSelect(key) },
                contentAlignment = Alignment.Center,
            ) { Text(label, style = MaterialTheme.typography.labelLarge, color = if (sel) Sanad.Text else Sanad.Secondary, maxLines = 1) }
        }
    }
}

@Composable
fun ToggleRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit, subtitle: String? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Sanad.Secondary)
        }
        Switch(
            checked = checked, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Sanad.Blue, uncheckedBorderColor = Sanad.Line, uncheckedTrackColor = Sanad.Line, uncheckedThumbColor = Color.White),
        )
    }
}

// ------------------------------------------------------------------ feedback

@Composable
fun Banner(text: String, tone: String = "info", modifier: Modifier = Modifier) {
    val (bg, fg) = when (tone) {
        "warn" -> Sanad.AmberSoft to Sanad.Amber
        "error" -> Sanad.RedSoft to Sanad.Red
        "ok" -> Sanad.GreenSoft to Sanad.Green
        else -> Sanad.BlueSoft to Sanad.Deep
    }
    Row(modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(bg).padding(12.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Outlined.Info, null, tint = fg, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = fg)
    }
}

@Composable
fun Pill(text: String, bg: Color, fg: Color) {
    Box(Modifier.clip(CircleShape).background(bg).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1)
    }
}

@Composable
fun StatusPill(status: String) {
    val (bg, fg) = when (status) {
        "new" -> Sanad.BlueSoft to Sanad.Blue
        "under_review" -> Sanad.AmberSoft to Sanad.Amber
        "contacted" -> Sanad.BlueSoft to Sanad.Deep
        "closed" -> Sanad.GreenSoft to Sanad.Green
        "cancelled" -> Sanad.RedSoft to Sanad.Red
        else -> Sanad.Surface to Sanad.Secondary
    }
    Pill(t("st_$status"), bg, fg)
}

@Composable
fun Loading(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Sanad.Blue, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
    }
}

@Composable
fun Empty(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 24.dp), contentAlignment = Alignment.Center) {
        Text(text, color = Sanad.Secondary, textAlign = TextAlign.Center)
    }
}

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(message, color = Sanad.Secondary, textAlign = TextAlign.Center)
        TextButton(onClick = onRetry) { Text(t("retry"), color = Sanad.Blue) }
    }
}

@Composable
fun Confirm(text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit, destructive: Boolean = true) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(text) },
        confirmButton = { TextButton(onClick = { onDismiss(); onConfirm() }) { Text(confirm, color = if (destructive) Sanad.Red else Sanad.Blue) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t("cancel"), color = Sanad.Secondary) } },
        containerColor = Sanad.Canvas,
        shape = RoundedCornerShape(20.dp),
    )
}

// ------------------------------------------------------------------ data loading

class Load<T>(val data: T?, val error: Throwable?, val loading: Boolean, val reload: () -> Unit)

@Composable
fun <T> rememberLoad(vararg keys: Any?, block: suspend () -> T): Load<T> {
    var data by remember { mutableStateOf<T?>(null) }
    var error by remember { mutableStateOf<Throwable?>(null) }
    var loading by remember { mutableStateOf(true) }
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(tick, *keys) {
        loading = true; error = null
        try { data = block() } catch (e: Throwable) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            error = e
        }
        loading = false
    }
    return Load(data, error, loading) { tick++ }
}

@Composable
fun <T> LoadView(load: Load<T>, content: @Composable (T) -> Unit) {
    val lang = LocalLang.current
    val d = load.data
    when {
        d != null -> content(d)
        load.error != null -> ErrorBox(errorMessage(lang, load.error)) { load.reload() }
        else -> Loading()
    }
}

/** Runs a suspending action with a busy flag and error text. */
class Action(private val scope: CoroutineScope, private val lang: () -> String) {
    var busy by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    fun run(onDone: () -> Unit = {}, block: suspend () -> Unit) {
        if (busy) return
        busy = true; error = null
        scope.launch {
            try { block(); onDone() } catch (e: Throwable) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                error = errorMessage(lang(), e)
            }
            busy = false
        }
    }
}

@Composable
fun rememberAction(): Action {
    val scope = rememberCoroutineScope()
    val lang = LocalLang.current
    val latest = remember { mutableStateOf(lang) }
    latest.value = lang
    return remember { Action(scope) { latest.value } }
}

// ------------------------------------------------------------------ pickers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> PickerSheet(
    title: String,
    items: List<T>,
    label: @Composable (T) -> String,
    sub: @Composable (T) -> String? = { null },
    leading: @Composable (T) -> String? = { null },
    selected: (T) -> Boolean = { false },
    searchable: Boolean = true,
    onPick: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var q by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = Sanad.Canvas) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 8.dp))
            if (searchable) {
                OutlinedTextField(
                    value = q, onValueChange = { q = it }, singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Sanad.Secondary) },
                    placeholder = { Text(t("search"), color = Sanad.Secondary) },
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Sanad.Line, focusedBorderColor = Sanad.Blue,
                        unfocusedContainerColor = Sanad.Surface, focusedContainerColor = Sanad.Canvas),
                )
            }
        }
        val labels = items.map { it to (label(it) + " " + (sub(it) ?: "")) }
        val shown = labels.filter { q.isBlank() || it.second.contains(q.trim(), ignoreCase = true) }.map { it.first }
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 520.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
            items(shown) { item ->
                val lead = leading(item)
                ListRow(
                    title = label(item), subtitle = sub(item),
                    leading = lead?.let { { Text(it, fontSize = 22.sp) } },
                    trailing = if (selected(item)) ({ Icon(Icons.Outlined.Check, null, tint = Sanad.Blue) }) else null,
                    onClick = { onPick(item); onDismiss() },
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun CountrySheet(
    countries: List<Country>,
    title: String,
    selectedCode: String?,
    showDial: Boolean = false,
    onPick: (Country) -> Unit,
    onDismiss: () -> Unit,
) {
    val ar = isAr()
    PickerSheet(
        title = title,
        items = countries.filter { it.enabled },
        label = { if (ar) it.name_ar else it.name_en },
        sub = { if (showDial) it.dial_code else (if (ar) it.name_en else it.name_ar) },
        leading = { it.flag ?: "🏳️" },
        selected = { it.code == selectedCode },
        onPick = onPick, onDismiss = onDismiss,
    )
}

@Composable
fun countryName(countries: List<Country>, code: String?): String? {
    val c = countries.firstOrNull { it.code == code } ?: return code
    return (c.flag?.let { "$it " } ?: "") + if (isAr()) c.name_ar else c.name_en
}

@Composable
fun ScreenColumn(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxSize().background(Sanad.Canvas), content = content)
}

@Composable
fun BigNumber(text: String, color: Color = Sanad.Text) {
    Text(text, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
}
