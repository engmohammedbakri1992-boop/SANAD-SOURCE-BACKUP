package app.rork.p2dsiheyji1b9by4wsgetk.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.LocalLang
import app.rork.p2dsiheyji1b9by4wsgetk.i18n.t
import app.rork.p2dsiheyji1b9by4wsgetk.ui.components.ErrorBox
import app.rork.p2dsiheyji1b9by4wsgetk.ui.components.Loading
import app.rork.p2dsiheyji1b9by4wsgetk.ui.components.SanadLogo
import app.rork.p2dsiheyji1b9by4wsgetk.ui.screens.*
import app.rork.p2dsiheyji1b9by4wsgetk.ui.theme.Sanad
import app.rork.p2dsiheyji1b9by4wsgetk.ui.theme.SanadTheme

@Composable
fun SanadRoot(vm: AppVM) {
    CompositionLocalProvider(
        LocalLang provides vm.lang,
        LocalLayoutDirection provides if (vm.lang == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        SanadTheme {
            Box(Modifier.fillMaxSize().background(Sanad.Canvas)) {
                when (vm.phase) {
                    Phase.Loading -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        SanadLogo(72.dp); Spacer(Modifier.height(16.dp)); Loading()
                    }
                    Phase.Failed -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        SanadLogo(64.dp)
                        ErrorBox(if (!vm.api.isConfigured) t("config_missing") else t("error_network")) { vm.bootstrap() }
                    }
                    Phase.SignedOut -> SignedOutFlow(vm)
                    Phase.Registration -> RegistrationScreen(vm)
                    Phase.Ready -> ReadyShell(vm)
                }
            }
        }
    }
}

@Composable
private fun SignedOutFlow(vm: AppVM) {
    val top = vm.stack.lastOrNull()
    BackHandler(enabled = top != null) { vm.pop() }
    if (top is Screen.EmailAuth) EmailAuthScreen(vm, top.signUp) else WelcomeScreen(vm)
}

private data class TabDef(val key: String, val icon: ImageVector)

@Composable
private fun ReadyShell(vm: AppVM) {
    val tabs = if (vm.adminMode) listOf(
        TabDef("tab_overview", Icons.Outlined.Dashboard),
        TabDef("tab_requests", Icons.Outlined.Inbox),
        TabDef("tab_customers", Icons.Outlined.People),
        TabDef("tab_pricing", Icons.Outlined.ShowChart),
        TabDef("tab_more", Icons.Outlined.MoreHoriz),
    ) else listOf(
        TabDef("tab_home", Icons.Outlined.Calculate),
        TabDef("tab_inquiries", Icons.Outlined.ReceiptLong),
        TabDef("tab_beneficiaries", Icons.Outlined.Group),
        TabDef("tab_account", Icons.Outlined.Person),
    )
    val tab = vm.tab.coerceIn(0, tabs.lastIndex)
    BackHandler(enabled = vm.stack.isEmpty() && tab != 0) { vm.tab = 0 }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                if (vm.adminMode) when (tab) {
                    0 -> AdminOverviewTab(vm)
                    1 -> AdminInquiriesTab(vm)
                    2 -> AdminCustomersTab(vm)
                    3 -> AdminPricingTab(vm)
                    else -> AdminMoreTab(vm)
                } else when (tab) {
                    0 -> CalculatorTab(vm)
                    1 -> InquiriesTab(vm)
                    2 -> BeneficiariesTab(vm)
                    else -> AccountTab(vm)
                }
            }
            HorizontalDivider(color = Sanad.Line, thickness = 1.dp)
            NavigationBar(containerColor = Sanad.Canvas, tonalElevation = 0.dp) {
                tabs.forEachIndexed { i, d ->
                    NavigationBarItem(
                        selected = i == tab,
                        onClick = { vm.tab = i },
                        icon = { Icon(d.icon, null) },
                        label = { Text(t(d.key), maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Sanad.Blue, selectedTextColor = Sanad.Blue,
                            unselectedIconColor = Sanad.Secondary, unselectedTextColor = Sanad.Secondary,
                            indicatorColor = Sanad.BlueSoft,
                        ),
                    )
                }
            }
        }

        val top = vm.stack.lastOrNull()
        BackHandler(enabled = top != null) { vm.pop() }
        AnimatedContent(
            targetState = top,
            transitionSpec = { (fadeIn() + slideInHorizontally { it / 6 }) togetherWith fadeOut() },
            label = "stack",
        ) { s ->
            if (s != null) Box(Modifier.fillMaxSize().background(Sanad.Canvas)) { ScreenHost(vm, s) }
        }
    }
}

@Composable
private fun ScreenHost(vm: AppVM, s: Screen) {
    when (s) {
        is Screen.EmailAuth -> EmailAuthScreen(vm, s.signUp)
        is Screen.Review -> ReviewScreen(vm, s.from, s.amount)
        is Screen.Submitted -> SubmittedScreen(vm, s.id)
        is Screen.InquiryDetail -> InquiryDetailScreen(vm, s.id)
        is Screen.BeneficiaryEdit -> BeneficiaryEditScreen(vm, s.id)
        Screen.ProfileEdit -> ProfileEditScreen(vm)
        Screen.Privacy -> PrivacyScreen(vm)
        is Screen.AdminCustomer -> AdminCustomerScreen(vm, s.id)
        is Screen.AdminInquiry -> AdminInquiryScreen(vm, s.id)
        is Screen.AdminPair -> AdminPairScreen(vm, s.pairId)
        Screen.AdminCurrencies -> AdminCurrenciesScreen(vm)
        Screen.AdminDirectory -> AdminDirectoryScreen(vm)
        is Screen.AdminInstitution -> AdminInstitutionScreen(vm, s.id)
        Screen.AdminCountries -> AdminCountriesScreen(vm)
        Screen.AdminSettings -> AdminSettingsScreen(vm)
        Screen.AdminAdmins -> AdminAdminsScreen(vm)
        Screen.AdminAudit -> AdminAuditScreen(vm)
    }
}
