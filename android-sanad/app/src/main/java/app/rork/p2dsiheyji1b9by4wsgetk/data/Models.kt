package app.rork.p2dsiheyji1b9by4wsgetk.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Serializable
data class Profile(
    val id: String,
    val customer_ref: String = "",
    val full_name: String? = null,
    val email: String? = null,
    val phone_code: String? = null,
    val phone: String? = null,
    val residence_country: String? = null,
    val nationality: String? = null,
    val date_of_birth: String? = null,
    val preferred_language: String = "ar",
    val registration_step: Int = 0,
    val status: String = "active",
)

@Serializable
data class Identity(
    val user_id: String,
    val doc_type: String,
    val doc_number: String,
    val issuing_country: String,
    val expiry_date: String? = null,
    val verification_status: String = "pending",
)

@Serializable
data class Country(
    val code: String,
    val name_en: String,
    val name_ar: String,
    val dial_code: String,
    val currency_code: String? = null,
    val region: String = "other",
    val flag: String? = null,
    val enabled: Boolean = true,
    val sort: Int = 100,
)

@Serializable
data class Currency(
    val code: String,
    val name_en: String,
    val name_ar: String,
    val symbol: String? = null,
    val decimals: Int = 2,
    val enabled: Boolean = true,
    val sort: Int = 100,
)

@Serializable
data class CurrencyPair(val id: String, val from_code: String, val to_code: String, val enabled: Boolean = true)

@Serializable
data class CurrentRate(
    val pair_id: String,
    val from_code: String,
    val to_code: String,
    val rate: String? = null,
    val effective_at: String? = null,
    val stale: Boolean? = null,
)

@Serializable
data class RateRow(
    val id: String,
    val pair_id: String,
    val rate: String,
    val effective_at: String,
    val enabled: Boolean,
    val created_by_email: String? = null,
    val created_at: String,
)

@Serializable
data class Fee(
    val id: String? = null,
    val pair_id: String,
    val fixed_fee: String? = null,
    val percent_fee: String? = null,
    val min_fee: String? = null,
    val max_fee: String? = null,
    val min_amount: String? = null,
    val max_amount: String? = null,
    val enabled: Boolean = true,
    val updated_at: String? = null,
    val updated_by_email: String? = null,
)

@Serializable
data class Institution(
    val id: String,
    val country_code: String = "SD",
    val name_en: String,
    val name_ar: String,
    val kind: String = "bank",
    val account_types: List<String> = emptyList(),
    val enabled: Boolean = true,
    val sort: Int = 100,
)

@Serializable
data class InstField(
    val id: String,
    val institution_id: String,
    val field_key: String,
    val label_en: String,
    val label_ar: String,
    val required: Boolean = true,
    val pattern: String? = null,
    val min_length: Int? = null,
    val max_length: Int? = null,
    val keyboard: String = "text",
    val sort: Int = 100,
)

@Serializable
data class Beneficiary(
    val id: String,
    val user_id: String,
    val full_name: String,
    val country_code: String,
    val phone_code: String? = null,
    val phone: String? = null,
    val relationship: String? = null,
    val institution_id: String? = null,
    val account_type: String? = null,
    val account_details: JsonObject = JsonObject(emptyMap()),
    val is_demo: Boolean = true,
)

@Serializable
data class Inquiry(
    val id: String,
    val reference: String,
    val user_id: String? = null,
    val from_code: String,
    val to_code: String,
    val amount: String,
    val rate: String,
    val fee: String,
    val total: String,
    val receive_amount: String,
    val rate_effective_at: String,
    val calculated_at: String,
    val customer_snapshot: JsonObject = JsonObject(emptyMap()),
    val beneficiary_snapshot: JsonObject = JsonObject(emptyMap()),
    val customer_note: String? = null,
    val status: String,
    val created_at: String,
)

@Serializable
data class StatusEvent(
    val status: String,
    val note: String? = null,
    val changed_by_email: String? = null,
    val created_at: String,
)

@Serializable
data class Note(val note: String, val admin_email: String? = null, val created_at: String)

@Serializable
data class AppSettings(
    val company_name: String = "Sanad",
    val whatsapp: String? = null,
    val support_email: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val default_language: String = "ar",
    val maintenance_mode: Boolean = false,
    val maintenance_message_ar: String? = null,
    val maintenance_message_en: String? = null,
    val notifications_enabled: Boolean = true,
    val stale_rate_hours: Int = 24,
)

@Serializable
data class AdminUser(val user_id: String, val email: String, val role: String, val active: Boolean = true)

@Serializable
data class AuditEntry(
    val id: Long,
    val admin_email: String? = null,
    val action: String,
    val entity: String,
    val entity_id: String? = null,
    val details: JsonElement? = null,
    val created_at: String,
)

@Serializable
data class AdminCustomer(
    val id: String,
    val customer_ref: String,
    val full_name: String? = null,
    val email_masked: String? = null,
    val phone_masked: String? = null,
    val residence_country: String? = null,
    val status: String,
    val registration_step: Int,
    val verification: String,
    val created_at: String,
    val inquiries: Long = 0,
)

@Serializable
data class Quote(
    val status: String,
    val amount: String? = null,
    val rate: String? = null,
    val fee: String? = null,
    val fee_configured: Boolean? = null,
    val total: String? = null,
    val receive_amount: String? = null,
    val rate_effective_at: String? = null,
    val min_amount: String? = null,
    val max_amount: String? = null,
)

fun JsonObject.str(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull
