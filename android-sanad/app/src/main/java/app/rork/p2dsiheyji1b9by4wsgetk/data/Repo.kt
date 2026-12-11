package app.rork.p2dsiheyji1b9by4wsgetk.data

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.put
import java.net.URLEncoder

inline fun <reified T> JsonElement.decode(): T = SanadJson.decodeFromJsonElement(this)

inline fun <reified T> JsonElement.first(): T? = (this as? JsonArray)?.firstOrNull()?.let { SanadJson.decodeFromJsonElement<T>(it) }

fun enc(v: String): String = URLEncoder.encode(v, "UTF-8")

fun jsonOf(vararg pairs: kotlin.Pair<String, Any?>): JsonObject = JsonObject(pairs.associate { (k, v) ->
    k to when (v) {
        null -> JsonNull
        is JsonElement -> v
        is String -> JsonPrimitive(v)
        is Number -> JsonPrimitive(v)
        is Boolean -> JsonPrimitive(v)
        is List<*> -> JsonArray(v.map { JsonPrimitive(it.toString()) })
        else -> JsonPrimitive(v.toString())
    }
})

private const val FEE_COLS = "id,pair_id,fixed_fee::text,percent_fee::text,min_fee::text,max_fee::text,min_amount::text,max_amount::text,enabled,updated_at,updated_by_email"
private const val INQ_COLS = "id,reference,user_id,from_code,to_code,amount::text,rate::text,fee::text,total::text,receive_amount::text,rate_effective_at,calculated_at,customer_snapshot,beneficiary_snapshot,customer_note,status,created_at"

class Repo(val api: Api) {
    // ---- customer
    suspend fun myProfile(uid: String): Profile? = api.get("customer_profiles?id=eq.$uid&select=*").first()
    suspend fun updateProfile(uid: String, body: JsonObject) { api.update("customer_profiles", "id=eq.$uid", body) }
    suspend fun myIdentity(uid: String): Identity? = api.get("identity_records?user_id=eq.$uid&select=*").first()
    suspend fun saveIdentity(body: JsonObject) { api.upsert("identity_records", body, "user_id") }
    suspend fun deleteIdentity(uid: String) = api.delete("identity_records", "user_id=eq.$uid")
    suspend fun adminRole(uid: String): String? =
        api.get("admin_users?user_id=eq.$uid&active=eq.true&select=*").first<AdminUser>()?.role

    suspend fun settings(): AppSettings = api.get("app_settings?id=eq.1&select=*").first() ?: AppSettings()
    suspend fun countries(): List<Country> = api.get("countries?select=*&order=sort,name_en").decode()
    suspend fun currencies(): List<Currency> = api.get("currencies?select=*&order=sort").decode()
    suspend fun pairs(): List<CurrencyPair> = api.get("exchange_pairs?select=*&order=from_code").decode()
    suspend fun currentRates(): List<CurrentRate> = api.rpc("current_rates").decode()
    suspend fun quote(from: String, to: String, amount: String): Quote =
        api.rpc("quote", buildJsonObject { put("p_from", from); put("p_to", to); put("p_amount", JsonPrimitive(amount.toBigDecimal())) }).decode()

    suspend fun institutions(): List<Institution> = api.get("financial_institutions?select=*&order=sort").decode()
    suspend fun fields(): List<InstField> = api.get("institution_account_fields?select=*&order=sort").decode()

    suspend fun beneficiaries(uid: String): List<Beneficiary> =
        api.get("beneficiaries?user_id=eq.$uid&select=*&order=created_at.desc").decode()
    suspend fun saveBeneficiary(id: String?, body: JsonObject) {
        if (id == null) api.insert("beneficiaries", body) else api.update("beneficiaries", "id=eq.$id", body)
    }
    suspend fun deleteBeneficiary(id: String) = api.delete("beneficiaries", "id=eq.$id")

    suspend fun submitInquiry(from: String, to: String, amount: String, beneficiary: String, note: String?): String {
        val r = api.rpc("submit_inquiry", buildJsonObject {
            put("p_from", from); put("p_to", to); put("p_amount", JsonPrimitive(amount.toBigDecimal()))
            put("p_beneficiary", beneficiary); put("p_note", note)
        }) as JsonObject
        return r.str("id") ?: ""
    }

    suspend fun myInquiries(uid: String): List<Inquiry> = api.get("customer_requests?user_id=eq.$uid&select=$INQ_COLS&order=created_at.desc").decode()
    suspend fun inquiry(id: String): Inquiry? = api.get("customer_requests?id=eq.$id&select=$INQ_COLS").first()
    suspend fun history(id: String): List<StatusEvent> = api.get("request_status_history?request_id=eq.$id&select=*&order=created_at").decode()
    suspend fun cancelInquiry(id: String) { api.rpc("cancel_my_inquiry", buildJsonObject { put("p_id", id) }) }
    suspend fun deleteMyAccount() { api.rpc("delete_my_account") }

    // ---- admin
    suspend fun overview(): JsonObject = api.rpc("admin_overview") as JsonObject
    suspend fun adminCustomers(search: String?): List<AdminCustomer> =
        api.rpc("admin_customers", buildJsonObject { put("p_search", search) }).decode()
    suspend fun adminCustomer(id: String): JsonObject = api.rpc("admin_customer_detail", buildJsonObject { put("p_user", id) }) as JsonObject
    suspend fun revealCustomer(id: String): JsonObject = api.rpc("admin_reveal_customer", buildJsonObject { put("p_user", id) }) as JsonObject
    suspend fun requestContact(id: String): JsonObject = api.rpc("admin_request_contact", buildJsonObject { put("p_request", id) }) as JsonObject
    suspend fun setCustomerStatus(id: String, status: String) {
        api.rpc("admin_set_customer_status", buildJsonObject { put("p_user", id); put("p_status", status) })
    }
    suspend fun addCustomerNote(id: String, note: String) {
        api.rpc("admin_add_customer_note", buildJsonObject { put("p_user", id); put("p_note", note) })
    }
    suspend fun setIdentityStatus(id: String, status: String) {
        api.rpc("admin_set_identity_status", buildJsonObject { put("p_user", id); put("p_status", status) })
    }
    suspend fun allInquiries(status: String?, search: String?): List<Inquiry> {
        val f = buildString {
            if (status != null) append("&status=eq.$status")
            if (!search.isNullOrBlank()) append("&reference=ilike.*${enc(search.trim())}*")
        }
        return api.get("customer_requests?select=$INQ_COLS$f&order=created_at.desc&limit=200").decode()
    }
    suspend fun requestNotes(id: String): List<Note> = api.get("request_notes?request_id=eq.$id&select=note,admin_email,created_at&order=created_at.desc").decode()
    suspend fun updateRequestStatus(id: String, status: String, note: String?) {
        api.rpc("admin_update_request_status", buildJsonObject { put("p_id", id); put("p_status", status); put("p_note", note) })
    }
    suspend fun addRequestNote(id: String, note: String) {
        api.rpc("admin_add_request_note", buildJsonObject { put("p_id", id); put("p_note", note) })
    }
    suspend fun upsertCurrency(body: JsonObject) { api.rpc("admin_upsert_currency", buildJsonObject { put("p", body) }) }
    suspend fun upsertPair(from: String, to: String, enabled: Boolean) {
        api.rpc("admin_upsert_pair", buildJsonObject { put("p_from", from); put("p_to", to); put("p_enabled", enabled) })
    }
    suspend fun rates(pairId: String): List<RateRow> =
        api.get("exchange_rates?pair_id=eq.$pairId&select=id,pair_id,rate::text,effective_at,enabled,created_by_email,created_at&order=effective_at.desc&limit=50").decode()
    suspend fun addRate(pairId: String, rate: String) {
        api.rpc("admin_add_rate", buildJsonObject { put("p_pair", pairId); put("p_rate", JsonPrimitive(rate.toBigDecimal())) })
    }
    suspend fun setRateEnabled(id: String, enabled: Boolean) {
        api.rpc("admin_set_rate_enabled", buildJsonObject { put("p_rate", id); put("p_enabled", enabled) })
    }
    suspend fun fees(): List<Fee> = api.get("fee_settings?select=$FEE_COLS").decode()
    suspend fun upsertFee(body: JsonObject) { api.rpc("admin_upsert_fee", buildJsonObject { put("p", body) }) }
    suspend fun upsertInstitution(body: JsonObject) { api.rpc("admin_upsert_institution", buildJsonObject { put("p", body) }) }
    suspend fun upsertField(body: JsonObject) { api.rpc("admin_upsert_field", buildJsonObject { put("p", body) }) }
    suspend fun deleteField(id: String) { api.rpc("admin_delete_field", buildJsonObject { put("p_id", id) }) }
    suspend fun upsertCountry(body: JsonObject) { api.rpc("admin_upsert_country", buildJsonObject { put("p", body) }) }
    suspend fun updateSettings(body: JsonObject) { api.rpc("admin_update_settings", buildJsonObject { put("p", body) }) }
    suspend fun admins(): List<AdminUser> = api.get("admin_users?select=*&order=created_at").decode()
    suspend fun setAdmin(email: String, role: String) {
        api.rpc("admin_set_admin", buildJsonObject { put("p_email", email); put("p_role", role) })
    }
    suspend fun audit(): List<AuditEntry> = api.get("admin_audit_logs?select=*&order=created_at.desc&limit=200").decode()
}
