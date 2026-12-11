/* eslint-disable */
// AUTO-GENERATED — DO NOT EDIT
// Run migrations to regenerate.

export type Json =
  | string
  | number
  | boolean
  | null
  | { [key: string]: Json | undefined }
  | Json[]

export type Database = {
  // Allows to automatically instantiate createClient with right options
  // instead of createClient<Database, { PostgrestVersion: 'XX' }>(URL, KEY)
  __InternalSupabase: {
    PostgrestVersion: "17.1"
  }
  public: {
    Tables: {
      admin_audit_logs: {
        Row: {
          action: string
          admin_email: string | null
          admin_id: string | null
          created_at: string
          details: NonNullable<Json>
          entity: string
          entity_id: string | null
          id: number
        }
        ComputedFields: never
        Insert: {
          action: string
          admin_email?: string | null
          admin_id?: string | null
          created_at?: string
          details?: NonNullable<Json>
          entity: string
          entity_id?: string | null
          id?: never
        }
        Update: {
          action?: string
          admin_email?: string | null
          admin_id?: string | null
          created_at?: string
          details?: NonNullable<Json>
          entity?: string
          entity_id?: string | null
          id?: never
        }
        Relationships: []
      }
      admin_users: {
        Row: {
          active: boolean
          created_at: string
          email: string
          role: string
          user_id: string
        }
        ComputedFields: never
        Insert: {
          active?: boolean
          created_at?: string
          email: string
          role: string
          user_id: string
        }
        Update: {
          active?: boolean
          created_at?: string
          email?: string
          role?: string
          user_id?: string
        }
        Relationships: []
      }
      app_settings: {
        Row: {
          address: string | null
          bootstrap_admin_email: string | null
          company_name: string
          default_language: string
          id: number
          maintenance_message_ar: string | null
          maintenance_message_en: string | null
          maintenance_mode: boolean
          notifications_enabled: boolean
          phone: string | null
          stale_rate_hours: number
          support_email: string | null
          updated_at: string
          whatsapp: string | null
        }
        ComputedFields: never
        Insert: {
          address?: string | null
          bootstrap_admin_email?: string | null
          company_name?: string
          default_language?: string
          id?: number
          maintenance_message_ar?: string | null
          maintenance_message_en?: string | null
          maintenance_mode?: boolean
          notifications_enabled?: boolean
          phone?: string | null
          stale_rate_hours?: number
          support_email?: string | null
          updated_at?: string
          whatsapp?: string | null
        }
        Update: {
          address?: string | null
          bootstrap_admin_email?: string | null
          company_name?: string
          default_language?: string
          id?: number
          maintenance_message_ar?: string | null
          maintenance_message_en?: string | null
          maintenance_mode?: boolean
          notifications_enabled?: boolean
          phone?: string | null
          stale_rate_hours?: number
          support_email?: string | null
          updated_at?: string
          whatsapp?: string | null
        }
        Relationships: []
      }
      beneficiaries: {
        Row: {
          account_details: NonNullable<Json>
          account_type: string | null
          country_code: string
          created_at: string
          full_name: string
          id: string
          institution_id: string | null
          is_demo: boolean
          phone: string | null
          phone_code: string | null
          relationship: string | null
          updated_at: string
          user_id: string
        }
        ComputedFields: never
        Insert: {
          account_details?: NonNullable<Json>
          account_type?: string | null
          country_code: string
          created_at?: string
          full_name: string
          id?: string
          institution_id?: string | null
          is_demo?: boolean
          phone?: string | null
          phone_code?: string | null
          relationship?: string | null
          updated_at?: string
          user_id: string
        }
        Update: {
          account_details?: NonNullable<Json>
          account_type?: string | null
          country_code?: string
          created_at?: string
          full_name?: string
          id?: string
          institution_id?: string | null
          is_demo?: boolean
          phone?: string | null
          phone_code?: string | null
          relationship?: string | null
          updated_at?: string
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "beneficiaries_country_code_fkey"
            columns: ["country_code"]
            isOneToOne: false
            referencedRelation: "countries"
            referencedColumns: ["code"]
          },
          {
            foreignKeyName: "beneficiaries_institution_id_fkey"
            columns: ["institution_id"]
            isOneToOne: false
            referencedRelation: "financial_institutions"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "beneficiaries_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "customer_profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      countries: {
        Row: {
          code: string
          currency_code: string | null
          dial_code: string
          enabled: boolean
          flag: string | null
          name_ar: string
          name_en: string
          region: string
          sort: number
        }
        ComputedFields: never
        Insert: {
          code: string
          currency_code?: string | null
          dial_code: string
          enabled?: boolean
          flag?: string | null
          name_ar: string
          name_en: string
          region?: string
          sort?: number
        }
        Update: {
          code?: string
          currency_code?: string | null
          dial_code?: string
          enabled?: boolean
          flag?: string | null
          name_ar?: string
          name_en?: string
          region?: string
          sort?: number
        }
        Relationships: []
      }
      currencies: {
        Row: {
          code: string
          decimals: number
          enabled: boolean
          name_ar: string
          name_en: string
          sort: number
          symbol: string | null
          updated_at: string
        }
        ComputedFields: never
        Insert: {
          code: string
          decimals?: number
          enabled?: boolean
          name_ar: string
          name_en: string
          sort?: number
          symbol?: string | null
          updated_at?: string
        }
        Update: {
          code?: string
          decimals?: number
          enabled?: boolean
          name_ar?: string
          name_en?: string
          sort?: number
          symbol?: string | null
          updated_at?: string
        }
        Relationships: []
      }
      customer_notes: {
        Row: {
          admin_email: string | null
          created_at: string
          id: number
          note: string
          user_id: string
        }
        ComputedFields: never
        Insert: {
          admin_email?: string | null
          created_at?: string
          id?: never
          note: string
          user_id: string
        }
        Update: {
          admin_email?: string | null
          created_at?: string
          id?: never
          note?: string
          user_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "customer_notes_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "customer_profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      customer_profiles: {
        Row: {
          created_at: string
          customer_ref: string
          date_of_birth: string | null
          email: string | null
          full_name: string | null
          id: string
          nationality: string | null
          phone: string | null
          phone_code: string | null
          preferred_language: string
          registration_step: number
          residence_country: string | null
          status: string
          updated_at: string
        }
        ComputedFields: never
        Insert: {
          created_at?: string
          customer_ref?: string
          date_of_birth?: string | null
          email?: string | null
          full_name?: string | null
          id: string
          nationality?: string | null
          phone?: string | null
          phone_code?: string | null
          preferred_language?: string
          registration_step?: number
          residence_country?: string | null
          status?: string
          updated_at?: string
        }
        Update: {
          created_at?: string
          customer_ref?: string
          date_of_birth?: string | null
          email?: string | null
          full_name?: string | null
          id?: string
          nationality?: string | null
          phone?: string | null
          phone_code?: string | null
          preferred_language?: string
          registration_step?: number
          residence_country?: string | null
          status?: string
          updated_at?: string
        }
        Relationships: [
          {
            foreignKeyName: "customer_profiles_nationality_fkey"
            columns: ["nationality"]
            isOneToOne: false
            referencedRelation: "countries"
            referencedColumns: ["code"]
          },
          {
            foreignKeyName: "customer_profiles_residence_country_fkey"
            columns: ["residence_country"]
            isOneToOne: false
            referencedRelation: "countries"
            referencedColumns: ["code"]
          },
        ]
      }
      customer_requests: {
        Row: {
          amount: number
          beneficiary_id: string | null
          beneficiary_snapshot: NonNullable<Json>
          calculated_at: string
          created_at: string
          customer_note: string | null
          customer_snapshot: NonNullable<Json>
          fee: number
          from_code: string
          id: string
          rate: number
          rate_effective_at: string
          receive_amount: number
          reference: string
          status: string
          to_code: string
          total: number
          updated_at: string
          user_id: string | null
        }
        ComputedFields: never
        Insert: {
          amount: number
          beneficiary_id?: string | null
          beneficiary_snapshot: NonNullable<Json>
          calculated_at?: string
          created_at?: string
          customer_note?: string | null
          customer_snapshot: NonNullable<Json>
          fee: number
          from_code: string
          id?: string
          rate: number
          rate_effective_at: string
          receive_amount: number
          reference: string
          status?: string
          to_code: string
          total: number
          updated_at?: string
          user_id?: string | null
        }
        Update: {
          amount?: number
          beneficiary_id?: string | null
          beneficiary_snapshot?: NonNullable<Json>
          calculated_at?: string
          created_at?: string
          customer_note?: string | null
          customer_snapshot?: NonNullable<Json>
          fee?: number
          from_code?: string
          id?: string
          rate?: number
          rate_effective_at?: string
          receive_amount?: number
          reference?: string
          status?: string
          to_code?: string
          total?: number
          updated_at?: string
          user_id?: string | null
        }
        Relationships: [
          {
            foreignKeyName: "customer_requests_beneficiary_id_fkey"
            columns: ["beneficiary_id"]
            isOneToOne: false
            referencedRelation: "beneficiaries"
            referencedColumns: ["id"]
          },
          {
            foreignKeyName: "customer_requests_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: false
            referencedRelation: "customer_profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      exchange_pairs: {
        Row: {
          created_at: string
          enabled: boolean
          from_code: string
          id: string
          to_code: string
        }
        ComputedFields: never
        Insert: {
          created_at?: string
          enabled?: boolean
          from_code: string
          id?: string
          to_code: string
        }
        Update: {
          created_at?: string
          enabled?: boolean
          from_code?: string
          id?: string
          to_code?: string
        }
        Relationships: [
          {
            foreignKeyName: "exchange_pairs_from_code_fkey"
            columns: ["from_code"]
            isOneToOne: false
            referencedRelation: "currencies"
            referencedColumns: ["code"]
          },
          {
            foreignKeyName: "exchange_pairs_to_code_fkey"
            columns: ["to_code"]
            isOneToOne: false
            referencedRelation: "currencies"
            referencedColumns: ["code"]
          },
        ]
      }
      exchange_rates: {
        Row: {
          created_at: string
          created_by: string | null
          created_by_email: string | null
          effective_at: string
          enabled: boolean
          id: string
          pair_id: string
          rate: number
        }
        ComputedFields: never
        Insert: {
          created_at?: string
          created_by?: string | null
          created_by_email?: string | null
          effective_at?: string
          enabled?: boolean
          id?: string
          pair_id: string
          rate: number
        }
        Update: {
          created_at?: string
          created_by?: string | null
          created_by_email?: string | null
          effective_at?: string
          enabled?: boolean
          id?: string
          pair_id?: string
          rate?: number
        }
        Relationships: [
          {
            foreignKeyName: "exchange_rates_pair_id_fkey"
            columns: ["pair_id"]
            isOneToOne: false
            referencedRelation: "exchange_pairs"
            referencedColumns: ["id"]
          },
        ]
      }
      fee_settings: {
        Row: {
          enabled: boolean
          fixed_fee: number
          id: string
          max_amount: number | null
          max_fee: number | null
          min_amount: number | null
          min_fee: number | null
          pair_id: string
          percent_fee: number
          updated_at: string
          updated_by_email: string | null
        }
        ComputedFields: never
        Insert: {
          enabled?: boolean
          fixed_fee?: number
          id?: string
          max_amount?: number | null
          max_fee?: number | null
          min_amount?: number | null
          min_fee?: number | null
          pair_id: string
          percent_fee?: number
          updated_at?: string
          updated_by_email?: string | null
        }
        Update: {
          enabled?: boolean
          fixed_fee?: number
          id?: string
          max_amount?: number | null
          max_fee?: number | null
          min_amount?: number | null
          min_fee?: number | null
          pair_id?: string
          percent_fee?: number
          updated_at?: string
          updated_by_email?: string | null
        }
        Relationships: [
          {
            foreignKeyName: "fee_settings_pair_id_fkey"
            columns: ["pair_id"]
            isOneToOne: true
            referencedRelation: "exchange_pairs"
            referencedColumns: ["id"]
          },
        ]
      }
      financial_institutions: {
        Row: {
          account_types: string[]
          country_code: string
          enabled: boolean
          id: string
          kind: string
          name_ar: string
          name_en: string
          sort: number
          updated_at: string
        }
        ComputedFields: never
        Insert: {
          account_types?: string[]
          country_code?: string
          enabled?: boolean
          id?: string
          kind?: string
          name_ar: string
          name_en: string
          sort?: number
          updated_at?: string
        }
        Update: {
          account_types?: string[]
          country_code?: string
          enabled?: boolean
          id?: string
          kind?: string
          name_ar?: string
          name_en?: string
          sort?: number
          updated_at?: string
        }
        Relationships: [
          {
            foreignKeyName: "financial_institutions_country_code_fkey"
            columns: ["country_code"]
            isOneToOne: false
            referencedRelation: "countries"
            referencedColumns: ["code"]
          },
        ]
      }
      identity_records: {
        Row: {
          doc_number: string
          doc_type: string
          expiry_date: string | null
          issuing_country: string
          updated_at: string
          user_id: string
          verification_status: string
        }
        ComputedFields: never
        Insert: {
          doc_number: string
          doc_type: string
          expiry_date?: string | null
          issuing_country: string
          updated_at?: string
          user_id: string
          verification_status?: string
        }
        Update: {
          doc_number?: string
          doc_type?: string
          expiry_date?: string | null
          issuing_country?: string
          updated_at?: string
          user_id?: string
          verification_status?: string
        }
        Relationships: [
          {
            foreignKeyName: "identity_records_issuing_country_fkey"
            columns: ["issuing_country"]
            isOneToOne: false
            referencedRelation: "countries"
            referencedColumns: ["code"]
          },
          {
            foreignKeyName: "identity_records_user_id_fkey"
            columns: ["user_id"]
            isOneToOne: true
            referencedRelation: "customer_profiles"
            referencedColumns: ["id"]
          },
        ]
      }
      institution_account_fields: {
        Row: {
          field_key: string
          id: string
          institution_id: string
          keyboard: string
          label_ar: string
          label_en: string
          max_length: number | null
          min_length: number | null
          pattern: string | null
          required: boolean
          sort: number
        }
        ComputedFields: never
        Insert: {
          field_key: string
          id?: string
          institution_id: string
          keyboard?: string
          label_ar: string
          label_en: string
          max_length?: number | null
          min_length?: number | null
          pattern?: string | null
          required?: boolean
          sort?: number
        }
        Update: {
          field_key?: string
          id?: string
          institution_id?: string
          keyboard?: string
          label_ar?: string
          label_en?: string
          max_length?: number | null
          min_length?: number | null
          pattern?: string | null
          required?: boolean
          sort?: number
        }
        Relationships: [
          {
            foreignKeyName: "institution_account_fields_institution_id_fkey"
            columns: ["institution_id"]
            isOneToOne: false
            referencedRelation: "financial_institutions"
            referencedColumns: ["id"]
          },
        ]
      }
      request_notes: {
        Row: {
          admin_email: string | null
          created_at: string
          id: number
          note: string
          request_id: string
        }
        ComputedFields: never
        Insert: {
          admin_email?: string | null
          created_at?: string
          id?: never
          note: string
          request_id: string
        }
        Update: {
          admin_email?: string | null
          created_at?: string
          id?: never
          note?: string
          request_id?: string
        }
        Relationships: [
          {
            foreignKeyName: "request_notes_request_id_fkey"
            columns: ["request_id"]
            isOneToOne: false
            referencedRelation: "customer_requests"
            referencedColumns: ["id"]
          },
        ]
      }
      request_status_history: {
        Row: {
          changed_by_email: string | null
          created_at: string
          id: number
          note: string | null
          request_id: string
          status: string
        }
        ComputedFields: never
        Insert: {
          changed_by_email?: string | null
          created_at?: string
          id?: never
          note?: string | null
          request_id: string
          status: string
        }
        Update: {
          changed_by_email?: string | null
          created_at?: string
          id?: never
          note?: string | null
          request_id?: string
          status?: string
        }
        Relationships: [
          {
            foreignKeyName: "request_status_history_request_id_fkey"
            columns: ["request_id"]
            isOneToOne: false
            referencedRelation: "customer_requests"
            referencedColumns: ["id"]
          },
        ]
      }
    }
    Views: {
      [_ in never]: never
    }
    Functions: {
      admin_add_customer_note: {
        Args: { p_note: string; p_user: string }
        Returns: undefined
      }
      admin_add_rate: {
        Args: {
          p_effective_at?: string
          p_enabled?: boolean
          p_pair: string
          p_rate: number
        }
        Returns: string
      }
      admin_add_request_note: {
        Args: { p_id: string; p_note: string }
        Returns: undefined
      }
      admin_customer_detail: { Args: { p_user: string }; Returns: Json }
      admin_customers: {
        Args: { p_search?: string }
        Returns: {
          created_at: string
          customer_ref: string
          email_masked: string
          full_name: string
          id: string
          inquiries: number
          phone_masked: string
          registration_step: number
          residence_country: string
          status: string
          verification: string
        }[]
      }
      admin_delete_field: { Args: { p_id: string }; Returns: undefined }
      admin_overview: { Args: Record<PropertyKey, never>; Returns: Json }
      admin_request_contact: { Args: { p_request: string }; Returns: Json }
      admin_reveal_customer: { Args: { p_user: string }; Returns: Json }
      admin_role: { Args: Record<PropertyKey, never>; Returns: string }
      admin_set_admin: {
        Args: { p_email: string; p_role: string }
        Returns: undefined
      }
      admin_set_customer_status: {
        Args: { p_reason?: string; p_status: string; p_user: string }
        Returns: undefined
      }
      admin_set_identity_status: {
        Args: { p_status: string; p_user: string }
        Returns: undefined
      }
      admin_set_rate_enabled: {
        Args: { p_enabled: boolean; p_rate: string }
        Returns: undefined
      }
      admin_update_request_status: {
        Args: { p_id: string; p_note?: string; p_status: string }
        Returns: undefined
      }
      admin_update_settings: { Args: { p: Json }; Returns: undefined }
      admin_upsert_country: { Args: { p: Json }; Returns: undefined }
      admin_upsert_currency: { Args: { p: Json }; Returns: undefined }
      admin_upsert_fee: { Args: { p: Json }; Returns: undefined }
      admin_upsert_field: { Args: { p: Json }; Returns: string }
      admin_upsert_institution: { Args: { p: Json }; Returns: string }
      admin_upsert_pair: {
        Args: { p_enabled: boolean; p_from: string; p_to: string }
        Returns: string
      }
      cancel_my_inquiry: { Args: { p_id: string }; Returns: undefined }
      current_rates: {
        Args: Record<PropertyKey, never>
        Returns: {
          effective_at: string
          from_code: string
          pair_id: string
          rate: string
          stale: boolean
          to_code: string
        }[]
      }
      delete_my_account: {
        Args: Record<PropertyKey, never>
        Returns: undefined
      }
      is_admin: { Args: Record<PropertyKey, never>; Returns: boolean }
      log_admin: {
        Args: {
          p_action: string
          p_details: Json
          p_entity: string
          p_entity_id: string
        }
        Returns: undefined
      }
      mask_email: { Args: { p: string }; Returns: string }
      mask_text: { Args: { p: string }; Returns: string }
      quote: {
        Args: { p_amount: number; p_from: string; p_to: string }
        Returns: Json
      }
      require_admin: { Args: { p_roles?: string[] }; Returns: string }
      submit_inquiry: {
        Args: {
          p_amount: number
          p_beneficiary: string
          p_from: string
          p_note?: string
          p_to: string
        }
        Returns: Json
      }
    }
    Enums: {
      [_ in never]: never
    }
    CompositeTypes: {
      [_ in never]: never
    }
  }
}

type DatabaseWithoutInternals = Omit<Database, "__InternalSupabase">

type DefaultSchema = DatabaseWithoutInternals[Extract<keyof Database, "public">]

export type Tables<
  DefaultSchemaTableNameOrOptions extends
    | keyof (DefaultSchema["Tables"] & DefaultSchema["Views"])
    | { schema: keyof DatabaseWithoutInternals },
  TableName extends (DefaultSchemaTableNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof (DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"] &
        DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Views"])
    : never) = never,
> = DefaultSchemaTableNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? (DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"] &
      DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Views"])[TableName] extends {
      Row: infer R
    }
    ? R
    : never
  : DefaultSchemaTableNameOrOptions extends keyof (DefaultSchema["Tables"] &
        DefaultSchema["Views"])
    ? (DefaultSchema["Tables"] &
        DefaultSchema["Views"])[DefaultSchemaTableNameOrOptions] extends {
        Row: infer R
      }
      ? R
      : never
    : never

export type TablesInsert<
  DefaultSchemaTableNameOrOptions extends
    | keyof DefaultSchema["Tables"]
    | { schema: keyof DatabaseWithoutInternals },
  TableName extends (DefaultSchemaTableNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"]
    : never) = never,
> = DefaultSchemaTableNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"][TableName] extends {
      Insert: infer I
    }
    ? I
    : never
  : DefaultSchemaTableNameOrOptions extends keyof DefaultSchema["Tables"]
    ? DefaultSchema["Tables"][DefaultSchemaTableNameOrOptions] extends {
        Insert: infer I
      }
      ? I
      : never
    : never

export type TablesUpdate<
  DefaultSchemaTableNameOrOptions extends
    | keyof DefaultSchema["Tables"]
    | { schema: keyof DatabaseWithoutInternals },
  TableName extends (DefaultSchemaTableNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"]
    : never) = never,
> = DefaultSchemaTableNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"][TableName] extends {
      Update: infer U
    }
    ? U
    : never
  : DefaultSchemaTableNameOrOptions extends keyof DefaultSchema["Tables"]
    ? DefaultSchema["Tables"][DefaultSchemaTableNameOrOptions] extends {
        Update: infer U
      }
      ? U
      : never
    : never

export type Enums<
  DefaultSchemaEnumNameOrOptions extends
    | keyof DefaultSchema["Enums"]
    | { schema: keyof DatabaseWithoutInternals },
  EnumName extends (DefaultSchemaEnumNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[DefaultSchemaEnumNameOrOptions["schema"]]["Enums"]
    : never) = never,
> = DefaultSchemaEnumNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[DefaultSchemaEnumNameOrOptions["schema"]]["Enums"][EnumName]
  : DefaultSchemaEnumNameOrOptions extends keyof DefaultSchema["Enums"]
    ? DefaultSchema["Enums"][DefaultSchemaEnumNameOrOptions]
    : never

export type CompositeTypes<
  PublicCompositeTypeNameOrOptions extends
    | keyof DefaultSchema["CompositeTypes"]
    | { schema: keyof DatabaseWithoutInternals },
  CompositeTypeName extends (PublicCompositeTypeNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[PublicCompositeTypeNameOrOptions["schema"]]["CompositeTypes"]
    : never) = never,
> = PublicCompositeTypeNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[PublicCompositeTypeNameOrOptions["schema"]]["CompositeTypes"][CompositeTypeName]
  : PublicCompositeTypeNameOrOptions extends keyof DefaultSchema["CompositeTypes"]
    ? DefaultSchema["CompositeTypes"][PublicCompositeTypeNameOrOptions]
    : never

export const Constants = {
  public: {
    Enums: {},
  },
} as const
