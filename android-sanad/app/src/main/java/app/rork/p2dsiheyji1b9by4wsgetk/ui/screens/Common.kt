package app.rork.p2dsiheyji1b9by4wsgetk.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun Scroll(modifier: Modifier = Modifier, bottomInset: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxSize()
            .then(if (bottomInset) Modifier.navigationBarsPadding() else Modifier)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        content()
        Spacer(Modifier.height(32.dp))
    }
}

fun latin(s: String): String = s.map { c -> if (c in '٠'..'٩') ('0' + (c - '٠')) else c }.joinToString("")

fun validDate(s: String): Boolean = Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(latin(s.trim()))

fun validEmail(s: String): Boolean = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(s.trim())

fun digitsOnly(s: String): String = latin(s).filter { it.isDigit() }

fun openUri(ctx: Context, uri: String) {
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(ctx, uri, Toast.LENGTH_LONG).show()
    }
}

fun openWhatsApp(ctx: Context, phone: String) = openUri(ctx, "https://wa.me/" + digitsOnly(phone))
fun dial(ctx: Context, phone: String) {
    try {
        ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.filter { it.isDigit() || it == '+' })).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) { Toast.makeText(ctx, phone, Toast.LENGTH_LONG).show() }
}
fun sendEmail(ctx: Context, email: String, subject: String = "") = openUri(ctx, "mailto:$email" + if (subject.isNotBlank()) "?subject=" + Uri.encode(subject) else "")
