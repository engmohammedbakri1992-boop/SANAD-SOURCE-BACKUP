-- Sanad core schema: customers, reference data (countries, currencies, pairs, rates, fees),
-- Sudan banking directory, beneficiaries, inquiries, admins and audit log.
-- Every money value is numeric. Customers never write prices; admins write through audited functions.

-- ---------------------------------------------------------------- helpers

create table public.admin_users (
  user_id uuid primary key references auth.users(id) on delete cascade,
  email text not null,
  role text not null check (role in ('super_admin', 'admin', 'support')),
  active boolean not null default true,
  created_at timestamptz not null default now()
);

create table public.admin_audit_logs (
  id bigint generated always as identity primary key,
  admin_id uuid,
  admin_email text,
  action text not null,
  entity text not null,
  entity_id text,
  details jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now()
);
create index admin_audit_logs_created_idx on public.admin_audit_logs (created_at desc);

create or replace function public.is_admin() returns boolean
language sql stable security definer set search_path = public as $$
  select exists (select 1 from admin_users where user_id = auth.uid() and active);
$$;

create or replace function public.admin_role() returns text
language sql stable security definer set search_path = public as $$
  select role from admin_users where user_id = auth.uid() and active;
$$;

-- Raises unless the caller is an active admin with one of the roles (null = any admin role).
create or replace function public.require_admin(p_roles text[] default null) returns uuid
language plpgsql stable security definer set search_path = public as $$
declare v_role text;
begin
  select role into v_role from admin_users where user_id = auth.uid() and active;
  if v_role is null then
    raise exception 'not_authorized' using errcode = '42501';
  end if;
  if p_roles is not null and not (v_role = any (p_roles)) then
    raise exception 'role_not_allowed' using errcode = '42501';
  end if;
  return auth.uid();
end;
$$;

create or replace function public.log_admin(p_action text, p_entity text, p_entity_id text, p_details jsonb)
returns void language sql security definer set search_path = public as $$
  insert into admin_audit_logs (admin_id, admin_email, action, entity, entity_id, details)
  values (auth.uid(), (select email from admin_users where user_id = auth.uid()), p_action, p_entity, p_entity_id, coalesce(p_details, '{}'::jsonb));
$$;

create or replace function public.mask_text(p text) returns text
language sql immutable as $$
  select case
    when p is null or p = '' then p
    when length(p) <= 3 then repeat('•', length(p))
    else repeat('•', least(length(p) - 3, 6)) || right(p, 3)
  end;
$$;

create or replace function public.mask_email(p text) returns text
language sql immutable as $$
  select case
    when p is null or position('@' in p) = 0 then public.mask_text(p)
    else left(p, 1) || '•••@' || split_part(p, '@', 2)
  end;
$$;

-- ---------------------------------------------------------------- settings

create table public.app_settings (
  id int primary key default 1 check (id = 1),
  company_name text not null default 'Sanad',
  whatsapp text,
  support_email text,
  phone text,
  address text,
  default_language text not null default 'ar' check (default_language in ('ar', 'en')),
  maintenance_mode boolean not null default false,
  maintenance_message_ar text,
  maintenance_message_en text,
  notifications_enabled boolean not null default true,
  stale_rate_hours int not null default 24 check (stale_rate_hours between 1 and 720),
  bootstrap_admin_email text,
  updated_at timestamptz not null default now()
);

-- ---------------------------------------------------------------- reference data

create table public.countries (
  code text primary key check (code ~ '^[A-Z]{2}$'),
  name_en text not null,
  name_ar text not null,
  dial_code text not null check (dial_code ~ '^\+[0-9]{1,4}$'),
  currency_code text,
  region text not null default 'other' check (region in ('gulf', 'arab', 'turkey', 'africa', 'europe', 'americas', 'asia', 'oceania', 'other')),
  flag text,
  enabled boolean not null default true,
  sort int not null default 100
);

create table public.currencies (
  code text primary key check (code ~ '^[A-Z]{3}$'),
  name_en text not null,
  name_ar text not null,
  symbol text,
  decimals int not null default 2 check (decimals between 0 and 4),
  enabled boolean not null default true,
  sort int not null default 100,
  updated_at timestamptz not null default now()
);

create table public.exchange_pairs (
  id uuid primary key default gen_random_uuid(),
  from_code text not null references public.currencies(code),
  to_code text not null references public.currencies(code),
  enabled boolean not null default true,
  created_at timestamptz not null default now(),
  unique (from_code, to_code),
  check (from_code <> to_code)
);

create table public.exchange_rates (
  id uuid primary key default gen_random_uuid(),
  pair_id uuid not null references public.exchange_pairs(id) on delete cascade,
  rate numeric(24, 8) not null check (rate > 0),
  effective_at timestamptz not null default now(),
  enabled boolean not null default true,
  created_by uuid,
  created_by_email text,
  created_at timestamptz not null default now()
);
create index exchange_rates_pair_idx on public.exchange_rates (pair_id, effective_at desc);

create table public.fee_settings (
  id uuid primary key default gen_random_uuid(),
  pair_id uuid not null unique references public.exchange_pairs(id) on delete cascade,
  fixed_fee numeric(20, 4) not null default 0 check (fixed_fee >= 0),
  percent_fee numeric(7, 4) not null default 0 check (percent_fee >= 0 and percent_fee <= 100),
  min_fee numeric(20, 4) check (min_fee is null or min_fee >= 0),
  max_fee numeric(20, 4) check (max_fee is null or max_fee >= 0),
  min_amount numeric(20, 4) check (min_amount is null or min_amount >= 0),
  max_amount numeric(20, 4) check (max_amount is null or max_amount > 0),
  enabled boolean not null default true,
  updated_at timestamptz not null default now(),
  updated_by_email text
);

-- ---------------------------------------------------------------- Sudan directory

create table public.financial_institutions (
  id uuid primary key default gen_random_uuid(),
  country_code text not null default 'SD' references public.countries(code),
  name_en text not null,
  name_ar text not null,
  kind text not null default 'bank' check (kind in ('bank', 'wallet', 'other')),
  account_types text[] not null default '{}',
  enabled boolean not null default true,
  sort int not null default 100,
  updated_at timestamptz not null default now()
);

create table public.institution_account_fields (
  id uuid primary key default gen_random_uuid(),
  institution_id uuid not null references public.financial_institutions(id) on delete cascade,
  field_key text not null check (field_key ~ '^[a-z][a-z0-9_]{1,40}$'),
  label_en text not null,
  label_ar text not null,
  required boolean not null default true,
  pattern text,
  min_length int,
  max_length int,
  keyboard text not null default 'text' check (keyboard in ('text', 'number', 'phone')),
  sort int not null default 100,
  unique (institution_id, field_key)
);
create index institution_fields_inst_idx on public.institution_account_fields (institution_id, sort);

-- ---------------------------------------------------------------- customers

create table public.customer_profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  customer_ref text not null unique default ('SC-' || upper(substr(md5(gen_random_uuid()::text), 1, 7))),
  full_name text check (full_name is null or length(full_name) between 2 and 120),
  email text,
  phone_code text check (phone_code is null or phone_code ~ '^\+[0-9]{1,4}$'),
  phone text check (phone is null or phone ~ '^[0-9]{5,15}$'),
  residence_country text references public.countries(code),
  nationality text references public.countries(code),
  date_of_birth date check (date_of_birth is null or (date_of_birth > date '1900-01-01' and date_of_birth <= current_date - 16 * 365)),
  preferred_language text not null default 'ar' check (preferred_language in ('ar', 'en')),
  registration_step int not null default 0 check (registration_step between 0 and 4),
  status text not null default 'active' check (status in ('active', 'suspended')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index customer_profiles_created_idx on public.customer_profiles (created_at desc);

create table public.identity_records (
  user_id uuid primary key references public.customer_profiles(id) on delete cascade,
  doc_type text not null check (doc_type in ('passport', 'national_id', 'residence_permit')),
  doc_number text not null check (length(doc_number) between 4 and 30),
  issuing_country text not null references public.countries(code),
  expiry_date date,
  verification_status text not null default 'pending' check (verification_status in ('pending', 'verified', 'rejected')),
  updated_at timestamptz not null default now()
);

create table public.customer_notes (
  id bigint generated always as identity primary key,
  user_id uuid not null references public.customer_profiles(id) on delete cascade,
  admin_email text,
  note text not null check (length(note) between 1 and 2000),
  created_at timestamptz not null default now()
);

create table public.beneficiaries (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.customer_profiles(id) on delete cascade,
  full_name text not null check (length(full_name) between 2 and 120),
  country_code text not null references public.countries(code),
  phone_code text check (phone_code is null or phone_code ~ '^\+[0-9]{1,4}$'),
  phone text check (phone is null or phone ~ '^[0-9]{5,15}$'),
  relationship text check (relationship is null or length(relationship) <= 60),
  institution_id uuid references public.financial_institutions(id),
  account_type text,
  account_details jsonb not null default '{}'::jsonb,
  is_demo boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index beneficiaries_user_idx on public.beneficiaries (user_id, created_at desc);

-- ---------------------------------------------------------------- inquiries

create table public.customer_requests (
  id uuid primary key default gen_random_uuid(),
  reference text not null unique,
  user_id uuid references public.customer_profiles(id) on delete set null,
  beneficiary_id uuid references public.beneficiaries(id) on delete set null,
  from_code text not null,
  to_code text not null,
  amount numeric(20, 4) not null,
  rate numeric(24, 8) not null,
  fee numeric(20, 4) not null,
  total numeric(20, 4) not null,
  receive_amount numeric(24, 4) not null,
  rate_effective_at timestamptz not null,
  calculated_at timestamptz not null default now(),
  customer_snapshot jsonb not null,
  beneficiary_snapshot jsonb not null,
  customer_note text check (customer_note is null or length(customer_note) <= 500),
  status text not null default 'new' check (status in ('new', 'under_review', 'contacted', 'closed', 'cancelled')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index customer_requests_user_idx on public.customer_requests (user_id, created_at desc);
create index customer_requests_status_idx on public.customer_requests (status, created_at desc);

create table public.request_status_history (
  id bigint generated always as identity primary key,
  request_id uuid not null references public.customer_requests(id) on delete cascade,
  status text not null,
  note text,
  changed_by_email text,
  created_at timestamptz not null default now()
);
create index request_status_history_req_idx on public.request_status_history (request_id, created_at);

create table public.request_notes (
  id bigint generated always as identity primary key,
  request_id uuid not null references public.customer_requests(id) on delete cascade,
  admin_email text,
  note text not null check (length(note) between 1 and 2000),
  created_at timestamptz not null default now()
);

-- ---------------------------------------------------------------- triggers

create or replace function public.handle_new_user() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  insert into customer_profiles (id, email) values (new.id, new.email) on conflict (id) do nothing;
  if new.email is not null and exists (
    select 1 from app_settings where id = 1 and bootstrap_admin_email is not null
      and lower(bootstrap_admin_email) = lower(new.email)
  ) and not exists (select 1 from admin_users where role = 'super_admin') then
    insert into admin_users (user_id, email, role) values (new.id, lower(new.email), 'super_admin');
  end if;
  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created after insert on auth.users
  for each row execute function public.handle_new_user();

-- Customers may not change their status, reference or e-mail through the API.
create or replace function public.protect_profile_columns() returns trigger
language plpgsql as $$
begin
  if current_user in ('authenticated', 'anon') then
    new.id := old.id;
    new.status := old.status;
    new.customer_ref := old.customer_ref;
    new.email := old.email;
    new.created_at := old.created_at;
  end if;
  new.updated_at := now();
  return new;
end;
$$;
create trigger customer_profiles_protect before update on public.customer_profiles
  for each row execute function public.protect_profile_columns();

create or replace function public.protect_identity_columns() returns trigger
language plpgsql as $$
begin
  if current_user in ('authenticated', 'anon') then
    if tg_op = 'INSERT' then
      new.verification_status := 'pending';
    else
      new.user_id := old.user_id;
      -- Any change by the customer sends the record back for review.
      new.verification_status := 'pending';
    end if;
  end if;
  new.updated_at := now();
  return new;
end;
$$;
create trigger identity_records_protect before insert or update on public.identity_records
  for each row execute function public.protect_identity_columns();

-- Beneficiary account fields are validated against the institution's configured fields.
create or replace function public.validate_beneficiary() returns trigger
language plpgsql security definer set search_path = public as $$
declare
  f record;
  v text;
  v_inst financial_institutions;
begin
  new.is_demo := true;
  new.updated_at := now();
  if new.institution_id is null then
    return new;
  end if;
  select * into v_inst from financial_institutions where id = new.institution_id;
  if not found or not v_inst.enabled then
    raise exception 'institution_unavailable' using errcode = '22023';
  end if;
  if cardinality(v_inst.account_types) > 0 and new.account_type is not null
     and not (new.account_type = any (v_inst.account_types)) then
    raise exception 'invalid_account_type' using errcode = '22023';
  end if;
  for f in select * from institution_account_fields where institution_id = new.institution_id loop
    v := nullif(btrim(coalesce(new.account_details ->> f.field_key, '')), '');
    if v is null then
      if f.required then
        raise exception 'field_required:%', f.field_key using errcode = '22023';
      end if;
      continue;
    end if;
    if f.min_length is not null and length(v) < f.min_length then
      raise exception 'field_too_short:%', f.field_key using errcode = '22023';
    end if;
    if f.max_length is not null and length(v) > f.max_length then
      raise exception 'field_too_long:%', f.field_key using errcode = '22023';
    end if;
    if f.pattern is not null and v !~ f.pattern then
      raise exception 'field_invalid:%', f.field_key using errcode = '22023';
    end if;
  end loop;
  -- Never store secrets: refuse keys that look like PINs, passwords, CVV or OTP.
  if exists (
    select 1 from jsonb_object_keys(new.account_details) k
    where k ~* '(pin|password|passcode|cvv|cvc|otp|secret)'
  ) then
    raise exception 'forbidden_field' using errcode = '22023';
  end if;
  return new;
end;
$$;
create trigger beneficiaries_validate before insert or update on public.beneficiaries
  for each row execute function public.validate_beneficiary();

-- ---------------------------------------------------------------- RLS

alter table public.admin_users enable row level security;
alter table public.admin_audit_logs enable row level security;
alter table public.app_settings enable row level security;
alter table public.countries enable row level security;
alter table public.currencies enable row level security;
alter table public.exchange_pairs enable row level security;
alter table public.exchange_rates enable row level security;
alter table public.fee_settings enable row level security;
alter table public.financial_institutions enable row level security;
alter table public.institution_account_fields enable row level security;
alter table public.customer_profiles enable row level security;
alter table public.identity_records enable row level security;
alter table public.customer_notes enable row level security;
alter table public.beneficiaries enable row level security;
alter table public.customer_requests enable row level security;
alter table public.request_status_history enable row level security;
alter table public.request_notes enable row level security;

-- Admins: an admin reads the admin list; nobody writes it through the API.
create policy "admins read admin list" on public.admin_users for select to authenticated using (public.is_admin());
create policy "admins read audit log" on public.admin_audit_logs for select to authenticated using (public.is_admin());

-- Public reference data: signed-in users read enabled rows, admins read all. Writes only via admin functions.
create policy "read settings" on public.app_settings for select to authenticated using (true);
create policy "read countries" on public.countries for select to anon, authenticated using (enabled or public.is_admin());
create policy "read currencies" on public.currencies for select to authenticated using (enabled or public.is_admin());
create policy "read pairs" on public.exchange_pairs for select to authenticated using (enabled or public.is_admin());
create policy "admins read rates" on public.exchange_rates for select to authenticated using (public.is_admin());
create policy "read fees" on public.fee_settings for select to authenticated using (enabled or public.is_admin());
create policy "read institutions" on public.financial_institutions for select to authenticated using (enabled or public.is_admin());
create policy "read institution fields" on public.institution_account_fields for select to authenticated using (
  public.is_admin() or exists (select 1 from public.financial_institutions i where i.id = institution_id and i.enabled)
);

-- Customer's own profile.
create policy "own profile read" on public.customer_profiles for select to authenticated using (id = auth.uid());
create policy "own profile update" on public.customer_profiles for update to authenticated
  using (id = auth.uid()) with check (id = auth.uid());

-- Customer's own identity record (admins read it masked through admin functions only).
create policy "own identity read" on public.identity_records for select to authenticated using (user_id = auth.uid());
create policy "own identity insert" on public.identity_records for insert to authenticated with check (user_id = auth.uid());
create policy "own identity update" on public.identity_records for update to authenticated
  using (user_id = auth.uid()) with check (user_id = auth.uid());
create policy "own identity delete" on public.identity_records for delete to authenticated using (user_id = auth.uid());

-- Beneficiaries: owner only.
create policy "own beneficiaries read" on public.beneficiaries for select to authenticated using (user_id = auth.uid());
create policy "own beneficiaries insert" on public.beneficiaries for insert to authenticated with check (user_id = auth.uid());
create policy "own beneficiaries update" on public.beneficiaries for update to authenticated
  using (user_id = auth.uid()) with check (user_id = auth.uid());
create policy "own beneficiaries delete" on public.beneficiaries for delete to authenticated using (user_id = auth.uid());

-- Inquiries: owner reads; admins read; writes only via functions.
create policy "own requests read" on public.customer_requests for select to authenticated
  using (user_id = auth.uid() or public.is_admin());
create policy "request history read" on public.request_status_history for select to authenticated using (
  public.is_admin() or exists (select 1 from public.customer_requests r where r.id = request_id and r.user_id = auth.uid())
);
create policy "admins read request notes" on public.request_notes for select to authenticated using (public.is_admin());
create policy "admins read customer notes" on public.customer_notes for select to authenticated using (public.is_admin());

-- Customers never call admin helpers directly with a different identity; signed-out visitors run nothing.
revoke all on all tables in schema public from anon;
grant select on public.countries to anon;

-- ---------------------------------------------------------------- pricing

create or replace function public.quote(p_from text, p_to text, p_amount numeric)
returns jsonb language plpgsql stable security definer set search_path = public as $$
declare
  v_settings app_settings;
  v_from currencies;
  v_to currencies;
  v_pair exchange_pairs;
  v_rate exchange_rates;
  v_fee fee_settings;
  v_fee_amt numeric := 0;
  v_receive numeric;
  v_has_fee boolean := false;
begin
  select * into v_settings from app_settings where id = 1;
  if coalesce(v_settings.maintenance_mode, false) then
    return jsonb_build_object('status', 'maintenance');
  end if;
  select * into v_from from currencies where code = p_from;
  if not found or not v_from.enabled then return jsonb_build_object('status', 'currency_unavailable'); end if;
  select * into v_to from currencies where code = p_to;
  if not found or not v_to.enabled then return jsonb_build_object('status', 'currency_unavailable'); end if;
  select * into v_pair from exchange_pairs where from_code = p_from and to_code = p_to;
  if not found or not v_pair.enabled then return jsonb_build_object('status', 'pair_unavailable'); end if;

  select * into v_rate from exchange_rates
    where pair_id = v_pair.id and enabled and effective_at <= now()
    order by effective_at desc, created_at desc limit 1;
  if not found then return jsonb_build_object('status', 'no_rate'); end if;
  if v_rate.effective_at < now() - make_interval(hours => coalesce(v_settings.stale_rate_hours, 24)) then
    return jsonb_build_object('status', 'stale_rate', 'rate_effective_at', v_rate.effective_at);
  end if;

  if p_amount is null or p_amount <= 0 then
    return jsonb_build_object('status', 'invalid_amount', 'rate', v_rate.rate::text, 'rate_effective_at', v_rate.effective_at);
  end if;

  select * into v_fee from fee_settings where pair_id = v_pair.id and enabled;
  if found then
    v_has_fee := true;
    if v_fee.min_amount is not null and p_amount < v_fee.min_amount then
      return jsonb_build_object('status', 'below_min', 'min_amount', v_fee.min_amount::text, 'rate', v_rate.rate::text, 'rate_effective_at', v_rate.effective_at);
    end if;
    if v_fee.max_amount is not null and p_amount > v_fee.max_amount then
      return jsonb_build_object('status', 'above_max', 'max_amount', v_fee.max_amount::text, 'rate', v_rate.rate::text, 'rate_effective_at', v_rate.effective_at);
    end if;
    v_fee_amt := v_fee.fixed_fee + (p_amount * v_fee.percent_fee / 100);
    if v_fee.min_fee is not null and v_fee_amt < v_fee.min_fee then v_fee_amt := v_fee.min_fee; end if;
    if v_fee.max_fee is not null and v_fee_amt > v_fee.max_fee then v_fee_amt := v_fee.max_fee; end if;
  end if;
  v_fee_amt := round(v_fee_amt, v_from.decimals);
  v_receive := round(p_amount * v_rate.rate, v_to.decimals);

  return jsonb_build_object(
    'status', 'ok',
    'from', p_from,
    'to', p_to,
    'amount', round(p_amount, v_from.decimals)::text,
    'rate', v_rate.rate::text,
    'fee', v_fee_amt::text,
    'fee_configured', v_has_fee,
    'total', round(p_amount + v_fee_amt, v_from.decimals)::text,
    'receive_amount', v_receive::text,
    'rate_effective_at', v_rate.effective_at
  );
end;
$$;

create or replace function public.submit_inquiry(p_from text, p_to text, p_amount numeric, p_beneficiary uuid, p_note text default null)
returns jsonb language plpgsql security definer set search_path = public as $$
declare
  v_uid uuid := auth.uid();
  v_profile customer_profiles;
  v_ben beneficiaries;
  v_inst financial_institutions;
  v_q jsonb;
  v_ref text;
  v_id uuid;
  v_today int;
begin
  if v_uid is null then raise exception 'not_signed_in' using errcode = '42501'; end if;
  select * into v_profile from customer_profiles where id = v_uid;
  if not found then raise exception 'profile_missing' using errcode = '22023'; end if;
  if v_profile.status <> 'active' then raise exception 'account_suspended' using errcode = '42501'; end if;
  if v_profile.registration_step < 4 or v_profile.full_name is null or v_profile.phone is null then
    raise exception 'registration_incomplete' using errcode = '22023';
  end if;
  select * into v_ben from beneficiaries where id = p_beneficiary and user_id = v_uid;
  if not found then raise exception 'beneficiary_not_found' using errcode = '22023'; end if;
  select count(*) into v_today from customer_requests where user_id = v_uid and created_at > now() - interval '1 day';
  if v_today >= 20 then raise exception 'daily_limit_reached' using errcode = '22023'; end if;

  v_q := public.quote(p_from, p_to, p_amount);
  if v_q ->> 'status' <> 'ok' then
    raise exception 'quote_%', v_q ->> 'status' using errcode = '22023';
  end if;

  if v_ben.institution_id is not null then
    select * into v_inst from financial_institutions where id = v_ben.institution_id;
  end if;

  loop
    v_ref := 'SND-' || to_char(now(), 'YYMMDD') || '-' || upper(substr(md5(gen_random_uuid()::text), 1, 5));
    exit when not exists (select 1 from customer_requests where reference = v_ref);
  end loop;

  insert into customer_requests (
    reference, user_id, beneficiary_id, from_code, to_code, amount, rate, fee, total, receive_amount,
    rate_effective_at, customer_snapshot, beneficiary_snapshot, customer_note
  ) values (
    v_ref, v_uid, v_ben.id, p_from, p_to,
    (v_q ->> 'amount')::numeric, (v_q ->> 'rate')::numeric, (v_q ->> 'fee')::numeric,
    (v_q ->> 'total')::numeric, (v_q ->> 'receive_amount')::numeric,
    (v_q ->> 'rate_effective_at')::timestamptz,
    jsonb_build_object('customer_ref', v_profile.customer_ref, 'full_name', v_profile.full_name,
      'email', v_profile.email, 'phone', coalesce(v_profile.phone_code, '') || v_profile.phone,
      'residence_country', v_profile.residence_country),
    jsonb_build_object('full_name', v_ben.full_name, 'country', v_ben.country_code,
      'phone', coalesce(v_ben.phone_code, '') || coalesce(v_ben.phone, ''), 'relationship', v_ben.relationship,
      'institution_en', v_inst.name_en, 'institution_ar', v_inst.name_ar,
      'account_type', v_ben.account_type, 'account_details', v_ben.account_details, 'is_demo', true),
    nullif(btrim(p_note), '')
  ) returning id into v_id;

  insert into request_status_history (request_id, status, note) values (v_id, 'new', null);
  return jsonb_build_object('id', v_id, 'reference', v_ref);
end;
$$;

create or replace function public.cancel_my_inquiry(p_id uuid) returns void
language plpgsql security definer set search_path = public as $$
begin
  update customer_requests set status = 'cancelled', updated_at = now()
    where id = p_id and user_id = auth.uid() and status = 'new';
  if not found then raise exception 'cannot_cancel' using errcode = '22023'; end if;
  insert into request_status_history (request_id, status, note) values (p_id, 'cancelled', 'customer');
end;
$$;

create or replace function public.delete_my_account() returns void
language plpgsql security definer set search_path = public, auth as $$
declare v_uid uuid := auth.uid();
begin
  if v_uid is null then raise exception 'not_signed_in' using errcode = '42501'; end if;
  if exists (select 1 from admin_users where user_id = v_uid) then
    raise exception 'admin_cannot_self_delete' using errcode = '42501';
  end if;
  delete from beneficiaries where user_id = v_uid;
  delete from identity_records where user_id = v_uid;
  delete from customer_profiles where id = v_uid;
  delete from auth.users where id = v_uid;
end;
$$;

-- Current rate per pair, for the customer calculator.
create or replace function public.current_rates()
returns table (pair_id uuid, from_code text, to_code text, rate text, effective_at timestamptz, stale boolean)
language sql stable security definer set search_path = public as $$
  select p.id, p.from_code, p.to_code, r.rate::text, r.effective_at,
    r.effective_at < now() - make_interval(hours => (select stale_rate_hours from app_settings where id = 1))
  from exchange_pairs p
  join currencies cf on cf.code = p.from_code and cf.enabled
  join currencies ct on ct.code = p.to_code and ct.enabled
  left join lateral (
    select rate, effective_at from exchange_rates x
    where x.pair_id = p.id and x.enabled and x.effective_at <= now()
    order by x.effective_at desc, x.created_at desc limit 1
  ) r on true
  where p.enabled;
$$;

-- ---------------------------------------------------------------- admin functions

create or replace function public.admin_overview() returns jsonb
language plpgsql stable security definer set search_path = public as $$
begin
  perform require_admin();
  return jsonb_build_object(
    'customers', (select count(*) from customer_profiles where id not in (select user_id from admin_users)),
    'new_customers_7d', (select count(*) from customer_profiles where created_at > now() - interval '7 days' and id not in (select user_id from admin_users)),
    'inquiries', (select count(*) from customer_requests),
    'new', (select count(*) from customer_requests where status = 'new'),
    'under_review', (select count(*) from customer_requests where status = 'under_review'),
    'contacted', (select count(*) from customer_requests where status = 'contacted'),
    'closed', (select count(*) from customer_requests where status = 'closed'),
    'cancelled', (select count(*) from customer_requests where status = 'cancelled'),
    'active_currencies', (select count(*) from currencies where enabled),
    'active_pairs', (select count(*) from exchange_pairs where enabled),
    'pairs_with_rate', (select count(*) from current_rates() where rate is not null and not stale)
  );
end;
$$;

create or replace function public.admin_customers(p_search text default null)
returns table (id uuid, customer_ref text, full_name text, email_masked text, phone_masked text,
  residence_country text, status text, registration_step int, verification text, created_at timestamptz, inquiries bigint)
language plpgsql stable security definer set search_path = public as $$
declare v_s text := nullif(btrim(coalesce(p_search, '')), '');
begin
  perform require_admin();
  return query
    select c.id, c.customer_ref, c.full_name, mask_email(c.email), mask_text(coalesce(c.phone_code, '') || coalesce(c.phone, '')),
      c.residence_country, c.status, c.registration_step, coalesce(i.verification_status, 'not_submitted'), c.created_at,
      (select count(*) from customer_requests r where r.user_id = c.id)
    from customer_profiles c
    left join identity_records i on i.user_id = c.id
    where c.id not in (select user_id from admin_users)
      and (v_s is null or c.full_name ilike '%' || v_s || '%' or c.email ilike '%' || v_s || '%'
        or c.phone ilike '%' || v_s || '%' or c.customer_ref ilike '%' || v_s || '%')
    order by c.created_at desc
    limit 200;
end;
$$;

create or replace function public.admin_customer_detail(p_user uuid) returns jsonb
language plpgsql stable security definer set search_path = public as $$
declare v_c customer_profiles; v_i identity_records;
begin
  perform require_admin();
  select * into v_c from customer_profiles where id = p_user;
  if not found then raise exception 'not_found' using errcode = '22023'; end if;
  select * into v_i from identity_records where user_id = p_user;
  return jsonb_build_object(
    'id', v_c.id, 'customer_ref', v_c.customer_ref, 'full_name', v_c.full_name,
    'email', mask_email(v_c.email), 'phone', mask_text(coalesce(v_c.phone_code, '') || coalesce(v_c.phone, '')),
    'residence_country', v_c.residence_country, 'nationality', v_c.nationality,
    'date_of_birth', case when v_c.date_of_birth is null then null else to_char(v_c.date_of_birth, 'YYYY') || '-••-••' end,
    'preferred_language', v_c.preferred_language, 'status', v_c.status, 'registration_step', v_c.registration_step,
    'created_at', v_c.created_at,
    'identity', case when v_i.user_id is null then null else jsonb_build_object(
      'doc_type', v_i.doc_type, 'doc_number', mask_text(v_i.doc_number), 'issuing_country', v_i.issuing_country,
      'expiry_date', v_i.expiry_date, 'verification_status', v_i.verification_status) end,
    'beneficiaries', coalesce((select jsonb_agg(jsonb_build_object(
        'id', b.id, 'full_name', b.full_name, 'country', b.country_code, 'relationship', b.relationship,
        'institution_en', fi.name_en, 'institution_ar', fi.name_ar, 'account_type', b.account_type,
        'phone', mask_text(coalesce(b.phone_code, '') || coalesce(b.phone, ''))) order by b.created_at desc)
      from beneficiaries b left join financial_institutions fi on fi.id = b.institution_id where b.user_id = p_user), '[]'::jsonb),
    'requests', coalesce((select jsonb_agg(jsonb_build_object(
        'id', r.id, 'reference', r.reference, 'from', r.from_code, 'to', r.to_code, 'amount', r.amount::text,
        'status', r.status, 'created_at', r.created_at) order by r.created_at desc)
      from customer_requests r where r.user_id = p_user), '[]'::jsonb),
    'notes', coalesce((select jsonb_agg(jsonb_build_object('note', n.note, 'admin_email', n.admin_email, 'created_at', n.created_at) order by n.created_at desc)
      from customer_notes n where n.user_id = p_user), '[]'::jsonb)
  );
end;
$$;

-- Full contact and identity details: super admins only, every reveal is logged.
create or replace function public.admin_reveal_customer(p_user uuid) returns jsonb
language plpgsql security definer set search_path = public as $$
declare v_c customer_profiles; v_i identity_records;
begin
  perform require_admin(array['super_admin']);
  select * into v_c from customer_profiles where id = p_user;
  if not found then raise exception 'not_found' using errcode = '22023'; end if;
  select * into v_i from identity_records where user_id = p_user;
  perform log_admin('reveal_sensitive', 'customer', p_user::text, '{}'::jsonb);
  return jsonb_build_object('email', v_c.email, 'phone', coalesce(v_c.phone_code, '') || coalesce(v_c.phone, ''),
    'date_of_birth', v_c.date_of_birth, 'doc_number', v_i.doc_number);
end;
$$;

-- Contact details needed to answer an inquiry (support role and up); logged.
create or replace function public.admin_request_contact(p_request uuid) returns jsonb
language plpgsql security definer set search_path = public as $$
declare v_r customer_requests; v_c customer_profiles;
begin
  perform require_admin();
  select * into v_r from customer_requests where id = p_request;
  if not found then raise exception 'not_found' using errcode = '22023'; end if;
  select * into v_c from customer_profiles where id = v_r.user_id;
  perform log_admin('view_contact', 'request', p_request::text, '{}'::jsonb);
  return jsonb_build_object('email', coalesce(v_c.email, v_r.customer_snapshot ->> 'email'),
    'phone', coalesce(coalesce(v_c.phone_code, '') || v_c.phone, v_r.customer_snapshot ->> 'phone'));
end;
$$;

create or replace function public.admin_set_customer_status(p_user uuid, p_status text, p_reason text default null) returns void
language plpgsql security definer set search_path = public as $$
begin
  perform require_admin(array['super_admin', 'admin']);
  if p_status not in ('active', 'suspended') then raise exception 'invalid_status' using errcode = '22023'; end if;
  update customer_profiles set status = p_status where id = p_user;
  if not found then raise exception 'not_found' using errcode = '22023'; end if;
  perform log_admin('set_customer_status', 'customer', p_user::text, jsonb_build_object('status', p_status, 'reason', p_reason));
end;
$$;

create or replace function public.admin_add_customer_note(p_user uuid, p_note text) returns void
language plpgsql security definer set search_path = public as $$
begin
  perform require_admin();
  insert into customer_notes (user_id, admin_email, note)
    values (p_user, (select email from admin_users where user_id = auth.uid()), btrim(p_note));
  perform log_admin('add_customer_note', 'customer', p_user::text, '{}'::jsonb);
end;
$$;

create or replace function public.admin_set_identity_status(p_user uuid, p_status text) returns void
language plpgsql security definer set search_path = public as $$
begin
  perform require_admin(array['super_admin', 'admin']);
  if p_status not in ('pending', 'verified', 'rejected') then raise exception 'invalid_status' using errcode = '22023'; end if;
  update identity_records set verification_status = p_status where user_id = p_user;
  if not found then raise exception 'not_found' using errcode = '22023'; end if;
  perform log_admin('set_identity_status', 'customer', p_user::text, jsonb_build_object('status', p_status));
end;
$$;

create or replace function public.admin_update_request_status(p_id uuid, p_status text, p_note text default null) returns void
language plpgsql security definer set search_path = public as $$
declare v_email text;
begin
  perform require_admin();
  if p_status not in ('new', 'under_review', 'contacted', 'closed', 'cancelled') then
    raise exception 'invalid_status' using errcode = '22023';
  end if;
  update customer_requests set status = p_status, updated_at = now() where id = p_id;
  if not found then raise exception 'not_found' using errcode = '22023'; end if;
  select email into v_email from admin_users where user_id = auth.uid();
  insert into request_status_history (request_id, status, note, changed_by_email) values (p_id, p_status, nullif(btrim(p_note), ''), v_email);
  perform log_admin('update_request_status', 'request', p_id::text, jsonb_build_object('status', p_status));
end;
$$;

create or replace function public.admin_add_request_note(p_id uuid, p_note text) returns void
language plpgsql security definer set search_path = public as $$
begin
  perform require_admin();
  insert into request_notes (request_id, admin_email, note)
    values (p_id, (select email from admin_users where user_id = auth.uid()), btrim(p_note));
  perform log_admin('add_request_note', 'request', p_id::text, '{}'::jsonb);
end;
$$;

create or replace function public.admin_upsert_currency(p jsonb) returns void
language plpgsql security definer set search_path = public as $$
begin
  perform require_admin(array['super_admin', 'admin']);
  insert into currencies (code, name_en, name_ar, symbol, decimals, enabled, sort)
  values (upper(p ->> 'code'), p ->> 'name_en', p ->> 'name_ar', nullif(p ->> 'symbol', ''),
    coalesce((p ->> 'decimals')::int, 2), coalesce((p ->> 'enabled')::boolean, true), coalesce((p ->> 'sort')::int, 100))
  on conflict (code) do update set name_en = excluded.name_en, name_ar = excluded.name_ar, symbol = excluded.symbol,
    decimals = excluded.decimals, enabled = excluded.enabled, sort = excluded.sort, updated_at = now();
  perform log_admin('upsert_currency', 'currency', upper(p ->> 'code'), p);
end;
$$;

create or replace function public.admin_upsert_pair(p_from text, p_to text, p_enabled boolean) returns uuid
language plpgsql security definer set search_path = public as $$
declare v_id uuid;
begin
  perform require_admin(array['super_admin', 'admin']);
  insert into exchange_pairs (from_code, to_code, enabled) values (upper(p_from), upper(p_to), p_enabled)
  on conflict (from_code, to_code) do update set enabled = excluded.enabled
  returning id into v_id;
  perform log_admin('upsert_pair', 'pair', v_id::text, jsonb_build_object('from', p_from, 'to', p_to, 'enabled', p_enabled));
  return v_id;
end;
$$;

create or replace function public.admin_add_rate(p_pair uuid, p_rate numeric, p_effective_at timestamptz default null, p_enabled boolean default true) returns uuid
language plpgsql security definer set search_path = public as $$
declare v_id uuid; v_old numeric;
begin
  perform require_admin(array['super_admin', 'admin']);
  if p_rate is null or p_rate <= 0 then raise exception 'invalid_rate' using errcode = '22023'; end if;
  if not exists (select 1 from exchange_pairs where id = p_pair) then raise exception 'not_found' using errcode = '22023'; end if;
  select rate into v_old from exchange_rates where pair_id = p_pair and enabled and effective_at <= now()
    order by effective_at desc, created_at desc limit 1;
  insert into exchange_rates (pair_id, rate, effective_at, enabled, created_by, created_by_email)
  values (p_pair, p_rate, coalesce(p_effective_at, now()), coalesce(p_enabled, true), auth.uid(),
    (select email from admin_users where user_id = auth.uid()))
  returning id into v_id;
  perform log_admin('add_rate', 'pair', p_pair::text, jsonb_build_object('rate', p_rate::text, 'previous', v_old::text,
    'effective_at', coalesce(p_effective_at, now())));
  return v_id;
end;
$$;

create or replace function public.admin_set_rate_enabled(p_rate uuid, p_enabled boolean) returns void
language plpgsql security definer set search_path = public as $$
declare v_pair uuid;
begin
  perform require_admin(array['super_admin', 'admin']);
  update exchange_rates set enabled = p_enabled where id = p_rate returning pair_id into v_pair;
  if not found then raise exception 'not_found' using errcode = '22023'; end if;
  perform log_admin('set_rate_enabled', 'pair', v_pair::text, jsonb_build_object('rate_id', p_rate, 'enabled', p_enabled));
end;
$$;

create or replace function public.admin_upsert_fee(p jsonb) returns void
language plpgsql security definer set search_path = public as $$
declare v_pair uuid := (p ->> 'pair_id')::uuid;
begin
  perform require_admin(array['super_admin', 'admin']);
  if (p ->> 'min_amount') is not null and (p ->> 'max_amount') is not null
     and (p ->> 'min_amount')::numeric > (p ->> 'max_amount')::numeric then
    raise exception 'min_above_max' using errcode = '22023';
  end if;
  if (p ->> 'min_fee') is not null and (p ->> 'max_fee') is not null
     and (p ->> 'min_fee')::numeric > (p ->> 'max_fee')::numeric then
    raise exception 'min_above_max' using errcode = '22023';
  end if;
  insert into fee_settings (pair_id, fixed_fee, percent_fee, min_fee, max_fee, min_amount, max_amount, enabled, updated_by_email)
  values (v_pair, coalesce((p ->> 'fixed_fee')::numeric, 0), coalesce((p ->> 'percent_fee')::numeric, 0),
    (p ->> 'min_fee')::numeric, (p ->> 'max_fee')::numeric, (p ->> 'min_amount')::numeric, (p ->> 'max_amount')::numeric,
    coalesce((p ->> 'enabled')::boolean, true), (select email from admin_users where user_id = auth.uid()))
  on conflict (pair_id) do update set fixed_fee = excluded.fixed_fee, percent_fee = excluded.percent_fee,
    min_fee = excluded.min_fee, max_fee = excluded.max_fee, min_amount = excluded.min_amount, max_amount = excluded.max_amount,
    enabled = excluded.enabled, updated_by_email = excluded.updated_by_email, updated_at = now();
  perform log_admin('upsert_fee', 'pair', v_pair::text, p);
end;
$$;

create or replace function public.admin_upsert_institution(p jsonb) returns uuid
language plpgsql security definer set search_path = public as $$
declare v_id uuid := nullif(p ->> 'id', '')::uuid;
begin
  perform require_admin(array['super_admin', 'admin']);
  if v_id is null then
    insert into financial_institutions (country_code, name_en, name_ar, kind, account_types, enabled, sort)
    values (coalesce(p ->> 'country_code', 'SD'), p ->> 'name_en', p ->> 'name_ar', coalesce(p ->> 'kind', 'bank'),
      coalesce(array(select jsonb_array_elements_text(p -> 'account_types')), '{}'),
      coalesce((p ->> 'enabled')::boolean, true), coalesce((p ->> 'sort')::int, 100))
    returning id into v_id;
  else
    update financial_institutions set name_en = p ->> 'name_en', name_ar = p ->> 'name_ar',
      kind = coalesce(p ->> 'kind', kind),
      account_types = coalesce(array(select jsonb_array_elements_text(p -> 'account_types')), account_types),
      enabled = coalesce((p ->> 'enabled')::boolean, enabled), sort = coalesce((p ->> 'sort')::int, sort), updated_at = now()
    where id = v_id;
    if not found then raise exception 'not_found' using errcode = '22023'; end if;
  end if;
  perform log_admin('upsert_institution', 'institution', v_id::text, p);
  return v_id;
end;
$$;

create or replace function public.admin_upsert_field(p jsonb) returns uuid
language plpgsql security definer set search_path = public as $$
declare v_id uuid := nullif(p ->> 'id', '')::uuid;
begin
  perform require_admin(array['super_admin', 'admin']);
  if nullif(p ->> 'pattern', '') is not null then
    perform '' ~ (p ->> 'pattern'); -- raises on an invalid regular expression
  end if;
  if lower(p ->> 'field_key') ~ '(pin|password|passcode|cvv|cvc|otp|secret)' then
    raise exception 'forbidden_field' using errcode = '22023';
  end if;
  if v_id is null then
    insert into institution_account_fields (institution_id, field_key, label_en, label_ar, required, pattern, min_length, max_length, keyboard, sort)
    values ((p ->> 'institution_id')::uuid, lower(p ->> 'field_key'), p ->> 'label_en', p ->> 'label_ar',
      coalesce((p ->> 'required')::boolean, true), nullif(p ->> 'pattern', ''), (p ->> 'min_length')::int, (p ->> 'max_length')::int,
      coalesce(p ->> 'keyboard', 'text'), coalesce((p ->> 'sort')::int, 100))
    returning id into v_id;
  else
    update institution_account_fields set label_en = p ->> 'label_en', label_ar = p ->> 'label_ar',
      required = coalesce((p ->> 'required')::boolean, required), pattern = nullif(p ->> 'pattern', ''),
      min_length = (p ->> 'min_length')::int, max_length = (p ->> 'max_length')::int,
      keyboard = coalesce(p ->> 'keyboard', keyboard), sort = coalesce((p ->> 'sort')::int, sort)
    where id = v_id;
    if not found then raise exception 'not_found' using errcode = '22023'; end if;
  end if;
  perform log_admin('upsert_field', 'institution_field', v_id::text, p);
  return v_id;
end;
$$;

create or replace function public.admin_delete_field(p_id uuid) returns void
language plpgsql security definer set search_path = public as $$
begin
  perform require_admin(array['super_admin', 'admin']);
  delete from institution_account_fields where id = p_id;
  perform log_admin('delete_field', 'institution_field', p_id::text, '{}'::jsonb);
end;
$$;

create or replace function public.admin_upsert_country(p jsonb) returns void
language plpgsql security definer set search_path = public as $$
begin
  perform require_admin(array['super_admin', 'admin']);
  insert into countries (code, name_en, name_ar, dial_code, currency_code, region, flag, enabled, sort)
  values (upper(p ->> 'code'), p ->> 'name_en', p ->> 'name_ar', p ->> 'dial_code', nullif(upper(p ->> 'currency_code'), ''),
    coalesce(p ->> 'region', 'other'), nullif(p ->> 'flag', ''), coalesce((p ->> 'enabled')::boolean, true), coalesce((p ->> 'sort')::int, 100))
  on conflict (code) do update set name_en = excluded.name_en, name_ar = excluded.name_ar, dial_code = excluded.dial_code,
    currency_code = excluded.currency_code, region = excluded.region, flag = coalesce(excluded.flag, countries.flag),
    enabled = excluded.enabled, sort = excluded.sort;
  perform log_admin('upsert_country', 'country', upper(p ->> 'code'), p);
end;
$$;

create or replace function public.admin_update_settings(p jsonb) returns void
language plpgsql security definer set search_path = public as $$
begin
  perform require_admin(array['super_admin', 'admin']);
  update app_settings set
    company_name = coalesce(nullif(p ->> 'company_name', ''), company_name),
    whatsapp = nullif(p ->> 'whatsapp', ''),
    support_email = nullif(p ->> 'support_email', ''),
    phone = nullif(p ->> 'phone', ''),
    address = nullif(p ->> 'address', ''),
    default_language = coalesce(p ->> 'default_language', default_language),
    maintenance_mode = coalesce((p ->> 'maintenance_mode')::boolean, maintenance_mode),
    maintenance_message_ar = nullif(p ->> 'maintenance_message_ar', ''),
    maintenance_message_en = nullif(p ->> 'maintenance_message_en', ''),
    notifications_enabled = coalesce((p ->> 'notifications_enabled')::boolean, notifications_enabled),
    stale_rate_hours = coalesce((p ->> 'stale_rate_hours')::int, stale_rate_hours),
    updated_at = now()
  where id = 1;
  perform log_admin('update_settings', 'settings', '1', p);
end;
$$;

-- Super admins grant or remove admin access by e-mail of an existing account ('none' removes).
create or replace function public.admin_set_admin(p_email text, p_role text) returns void
language plpgsql security definer set search_path = public, auth as $$
declare v_uid uuid;
begin
  perform require_admin(array['super_admin']);
  select id into v_uid from auth.users where lower(email) = lower(btrim(p_email));
  if v_uid is null then raise exception 'user_not_found' using errcode = '22023'; end if;
  if v_uid = auth.uid() then raise exception 'cannot_change_self' using errcode = '22023'; end if;
  if p_role = 'none' then
    delete from admin_users where user_id = v_uid;
  elsif p_role in ('super_admin', 'admin', 'support') then
    insert into admin_users (user_id, email, role) values (v_uid, lower(btrim(p_email)), p_role)
    on conflict (user_id) do update set role = excluded.role, active = true;
  else
    raise exception 'invalid_role' using errcode = '22023';
  end if;
  perform log_admin('set_admin', 'admin', v_uid::text, jsonb_build_object('email', lower(p_email), 'role', p_role));
end;
$$;

-- Lock down function execution: signed-out visitors run nothing; helpers are internal.
revoke execute on all functions in schema public from public, anon;
grant execute on all functions in schema public to authenticated;
-- The countries policy (readable before sign-in) checks is_admin(), which is false for visitors.
grant execute on function public.is_admin() to anon;
revoke execute on function public.log_admin(text, text, text, jsonb) from authenticated;
revoke execute on function public.handle_new_user() from authenticated;
revoke execute on function public.validate_beneficiary() from authenticated;
