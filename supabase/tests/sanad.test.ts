import { afterAll, beforeAll, describe, expect, test } from "bun:test";
import { createTestDatabase } from "./rls-harness";

const ADMIN = "11111111-1111-4111-8111-111111111111";
const ALICE = "22222222-2222-4222-8222-222222222222";
const BOB = "33333333-3333-4333-8333-333333333333";
const INST = "5a0d0001-0000-4000-8000-000000000001";

let db: Awaited<ReturnType<typeof createTestDatabase>>;

type Q = <T = Record<string, unknown>>(sql: string, params?: unknown[]) => Promise<T[]>;
async function fails(q: Q, sql: string, params: unknown[] = [], msg?: RegExp) {
  let err: unknown = null;
  await q("savepoint t");
  try {
    await q(sql, params);
  } catch (e) {
    err = e;
  }
  await q("rollback to savepoint t");
  expect(err).not.toBeNull();
  if (msg) expect(String((err as Error).message)).toMatch(msg);
}

beforeAll(async () => {
  db = await createTestDatabase({ auth: "supabase" });
  await db.admin(`insert into auth.users (id, email) values ($1, 'eng.mohammedbakri1992@gmail.com')`, [ADMIN]);
  await db.admin(`insert into auth.users (id, email) values ($1, 'alice@example.com')`, [ALICE]);
  await db.admin(`insert into auth.users (id, email) values ($1, 'bob@example.com')`, [BOB]);
  await db.admin(
    `update customer_profiles set full_name='Alice A', phone_code='+971', phone='501234567', residence_country='AE', registration_step=4 where id=$1`,
    [ALICE],
  );
  await db.admin(
    `insert into beneficiaries (id, user_id, full_name, country_code, institution_id, account_type, account_details)
     values ('bbbbbbbb-0000-4000-8000-000000000001', $1, 'Ahmed', 'SD', $2, 'savings', '{"account_holder":"Ahmed","account_number":"1234567"}')`,
    [ALICE, INST],
  );
});
afterAll(() => db.close());

describe("accounts", () => {
  test("bootstrap email becomes super admin, others do not", async () => {
    const rows = await db.admin<{ user_id: string; role: string }>(`select user_id, role from admin_users`);
    expect(rows).toEqual([{ user_id: ADMIN, role: "super_admin" }]);
  });

  test("customer cannot make themself admin", async () => {
    await db.as({ userId: ALICE }, async (q) => {
      await fails(q, `insert into admin_users (user_id, email, role) values ($1, 'x', 'super_admin')`, [ALICE]);
    });
    await db.as({ userId: ALICE }, async (q) => {
      await fails(q, `select admin_set_admin('alice@example.com', 'admin')`, [], /not_authorized/);
    });
  });

  test("customer cannot change own status or ref", async () => {
    await db.as({ userId: ALICE }, async (q) => {
      await q(`update customer_profiles set status='suspended', customer_ref='HACK', full_name='Alice B' where id=$1`, [ALICE]);
      const [p] = await q<{ status: string; customer_ref: string; full_name: string }>(
        `select status, customer_ref, full_name from customer_profiles where id=$1`,
        [ALICE],
      );
      expect(p.status).toBe("active");
      expect(p.customer_ref).not.toBe("HACK");
      expect(p.full_name).toBe("Alice B");
    });
  });

  test("customers see only their own profile, beneficiaries and identity", async () => {
    await db.as({ userId: BOB }, async (q) => {
      expect((await q(`select id from customer_profiles`)).length).toBe(1);
      expect(await q(`select id from beneficiaries`)).toEqual([]);
      await fails(q, `insert into beneficiaries (user_id, full_name, country_code) values ($1, 'XY', 'SD')`, [ALICE]);
    });
  });

  test("identity verification cannot be self-set", async () => {
    await db.as({ userId: BOB }, async (q) => {
      await q(
        `insert into identity_records (user_id, doc_type, doc_number, issuing_country, verification_status) values ($1, 'passport', 'P1234567', 'SD', 'verified')`,
        [BOB],
      );
      const [r] = await q<{ verification_status: string }>(`select verification_status from identity_records`);
      expect(r.verification_status).toBe("pending");
    });
  });

  test("anon reads only countries", async () => {
    await db.as("anon", async (q) => {
      expect((await q(`select code from countries`)).length).toBeGreaterThan(10);
      await fails(q, `select * from customer_profiles`, []);
      await fails(q, `select quote('USD','SDG',100)`, []);
    });
  });
});

describe("beneficiary validation", () => {
  test("required field and pattern enforced, secrets refused", async () => {
    await db.as({ userId: BOB }, async (q) => {
      await fails(q, `insert into beneficiaries (user_id, full_name, country_code, institution_id, account_details) values ($1,'X','SD',$2,'{"account_holder":"XY"}')`, [BOB, INST], /field_required:account_number/);
    });
    await db.as({ userId: BOB }, async (q) => {
      await fails(q, `insert into beneficiaries (user_id, full_name, country_code, institution_id, account_details) values ($1,'X','SD',$2,'{"account_holder":"XY","account_number":"12ab"}')`, [BOB, INST], /field_/);
    });
    await db.as({ userId: BOB }, async (q) => {
      await fails(q, `insert into beneficiaries (user_id, full_name, country_code, institution_id, account_details) values ($1,'X','SD',$2,'{"account_holder":"XY","account_number":"1234567","pin":"1234"}')`, [BOB, INST], /forbidden_field/);
    });
  });
});

describe("pricing and inquiries", () => {
  test("no rate until admin sets one; customers cannot set rates", async () => {
    await db.as({ userId: ALICE }, async (q) => {
      const [r] = await q<{ quote: { status: string } }>(`select quote('USD','SDG',100)`);
      expect(r.quote.status).toBe("no_rate");
      await fails(q, `insert into exchange_rates (pair_id, rate) select id, 5 from exchange_pairs limit 1`, []);
      await fails(q, `select admin_add_rate((select id from exchange_pairs limit 1), 5)`, [], /not_authorized/);
      await fails(q, `select submit_inquiry('USD','SDG',100,'bbbbbbbb-0000-4000-8000-000000000001')`, [], /quote_no_rate/);
    });
  });

  test("admin sets rate and fee, customer submits, snapshot survives rate change", async () => {
    await db.as({ userId: ADMIN }, async (q) => {
      const [pair] = await q<{ id: string }>(`select id from exchange_pairs where from_code='USD' and to_code='SDG'`);
      await q(`select admin_add_rate($1, 600.5)`, [pair.id]);
      await q(`select admin_upsert_fee($1::jsonb)`, [JSON.stringify({ pair_id: pair.id, fixed_fee: 2, percent_fee: 1 })]);
      const logs = await q(`select action from admin_audit_logs`);
      expect(logs.length).toBe(2);
    });
    // Persist the rate/fee outside the rolled back transaction.
    const [pair] = await db.admin<{ id: string }>(`select id from exchange_pairs where from_code='USD' and to_code='SDG'`);
    await db.admin(`insert into exchange_rates (pair_id, rate, effective_at) values ($1, 600.5, now() - interval '1 minute')`, [pair.id]);
    await db.admin(`insert into fee_settings (pair_id, fixed_fee, percent_fee) values ($1, 2, 1)`, [pair.id]);

    await db.as({ userId: ALICE }, async (q) => {
      const [r] = await q<{ quote: Record<string, string> }>(`select quote('USD','SDG',100)`);
      expect(r.quote.status).toBe("ok");
      expect(r.quote.fee).toBe("3.00");
      expect(r.quote.total).toBe("103.00");
      expect(r.quote.receive_amount).toBe("60050.00");
      const [s] = await q<{ submit_inquiry: { id: string; reference: string } }>(
        `select submit_inquiry('USD','SDG',100,'bbbbbbbb-0000-4000-8000-000000000001','hi')`,
      );
      expect(s.submit_inquiry.reference).toMatch(/^SND-\d{6}-[A-F0-9]{5}$/);
      expect(await q(`update customer_requests set rate = 1 returning id`)).toEqual([]);
      await fails(q, `insert into exchange_rates (pair_id, rate) values ($1, 999)`, [pair.id]);
    });
  });

  test("customers cannot read others' inquiries or admin functions", async () => {
    await db.admin(
      `insert into customer_requests (reference, user_id, from_code, to_code, amount, rate, fee, total, receive_amount, rate_effective_at, customer_snapshot, beneficiary_snapshot)
       values ('SND-TEST', $1, 'USD','SDG', 10, 600, 0, 10, 6000, now(), '{}', '{}')`,
      [ALICE],
    );
    await db.as({ userId: BOB }, async (q) => {
      expect(await q(`select id from customer_requests`)).toEqual([]);
      await fails(q, `select admin_overview()`, [], /not_authorized/);
      await fails(q, `select * from admin_customers(null)`, [], /not_authorized/);
      await fails(q, `select admin_update_request_status((select id from customer_requests limit 1), 'closed')`, [], /not_authorized/);
    });
    await db.as({ userId: ALICE }, async (q) => {
      const rows = await q<{ rate: string }>(`select rate::text from customer_requests where reference='SND-TEST'`);
      expect(rows.length).toBe(1);
      const upd = await q(`update customer_requests set rate = 1 where reference='SND-TEST' returning id`).catch(() => []);
      expect(upd).toEqual([]);
    });
    await db.as({ userId: ADMIN }, async (q) => {
      const [o] = await q<{ admin_overview: { inquiries: number } }>(`select admin_overview()`);
      expect(o.admin_overview.inquiries).toBe(1);
      const cs = await q<{ email_masked: string }>(`select * from admin_customers(null)`);
      expect(cs.length).toBe(2);
      expect(cs.every((c) => !c.email_masked.includes("alice@"))).toBe(true);
      const [r] = await q<{ id: string }>(`select id from customer_requests where reference='SND-TEST'`);
      await q(`select admin_update_request_status($1, 'under_review', 'checking')`, [r.id]);
      // Snapshot amounts never change when status changes.
      const [after] = await q<{ rate: string; status: string }>(`select rate::text, status from customer_requests where id=$1`, [r.id]);
      expect(after.status).toBe("under_review");
      expect(after.rate).toBe("600.00000000");
    });
  });

  test("customer can cancel only own new inquiry", async () => {
    const [r] = await db.admin<{ id: string }>(`select id from customer_requests where reference='SND-TEST'`);
    await db.as({ userId: BOB }, async (q) => {
      await fails(q, `select cancel_my_inquiry($1)`, [r.id], /cannot_cancel/);
    });
    await db.as({ userId: ALICE }, async (q) => {
      await q(`select cancel_my_inquiry($1)`, [r.id]);
      const [x] = await q<{ status: string }>(`select status from customer_requests where id=$1`, [r.id]);
      expect(x.status).toBe("cancelled");
    });
  });
});
