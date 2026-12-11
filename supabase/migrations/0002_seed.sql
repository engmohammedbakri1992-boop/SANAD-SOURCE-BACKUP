-- Sanad starting data: settings, countries, currencies, pairs to SDG (no rates: the admin enters them),
-- and the Sudan banking directory. Safe to replay.

insert into public.app_settings (id, company_name, bootstrap_admin_email)
values (1, 'Sanad', 'eng.mohammedbakri1992@gmail.com')
on conflict (id) do update set bootstrap_admin_email = excluded.bootstrap_admin_email;

insert into public.currencies (code, name_en, name_ar, symbol, decimals, sort) values
  ('SDG', 'Sudanese Pound', 'جنيه سوداني', 'ج.س', 2, 1),
  ('USD', 'US Dollar', 'دولار أمريكي', '$', 2, 2),
  ('SAR', 'Saudi Riyal', 'ريال سعودي', 'ر.س', 2, 3),
  ('AED', 'UAE Dirham', 'درهم إماراتي', 'د.إ', 2, 4),
  ('QAR', 'Qatari Riyal', 'ريال قطري', 'ر.ق', 2, 5),
  ('KWD', 'Kuwaiti Dinar', 'دينار كويتي', 'د.ك', 3, 6),
  ('BHD', 'Bahraini Dinar', 'دينار بحريني', 'د.ب', 3, 7),
  ('OMR', 'Omani Rial', 'ريال عماني', 'ر.ع', 3, 8),
  ('EGP', 'Egyptian Pound', 'جنيه مصري', 'ج.م', 2, 9),
  ('TRY', 'Turkish Lira', 'ليرة تركية', '₺', 2, 10),
  ('GBP', 'British Pound', 'جنيه إسترليني', '£', 2, 11),
  ('EUR', 'Euro', 'يورو', '€', 2, 12),
  ('CAD', 'Canadian Dollar', 'دولار كندي', 'C$', 2, 13),
  ('AUD', 'Australian Dollar', 'دولار أسترالي', 'A$', 2, 14),
  ('SEK', 'Swedish Krona', 'كرونة سويدية', 'kr', 2, 15),
  ('NOK', 'Norwegian Krone', 'كرونة نرويجية', 'kr', 2, 16),
  ('JOD', 'Jordanian Dinar', 'دينار أردني', 'د.أ', 3, 17),
  ('LYD', 'Libyan Dinar', 'دينار ليبي', 'ل.د', 3, 18),
  ('UGX', 'Ugandan Shilling', 'شلن أوغندي', 'USh', 0, 19),
  ('KES', 'Kenyan Shilling', 'شلن كيني', 'KSh', 2, 20),
  ('MYR', 'Malaysian Ringgit', 'رينغيت ماليزي', 'RM', 2, 21)
on conflict (code) do nothing;

insert into public.countries (code, name_en, name_ar, dial_code, currency_code, region, flag, sort) values
  ('SA', 'Saudi Arabia', 'السعودية', '+966', 'SAR', 'gulf', '🇸🇦', 1),
  ('AE', 'United Arab Emirates', 'الإمارات', '+971', 'AED', 'gulf', '🇦🇪', 2),
  ('QA', 'Qatar', 'قطر', '+974', 'QAR', 'gulf', '🇶🇦', 3),
  ('KW', 'Kuwait', 'الكويت', '+965', 'KWD', 'gulf', '🇰🇼', 4),
  ('BH', 'Bahrain', 'البحرين', '+973', 'BHD', 'gulf', '🇧🇭', 5),
  ('OM', 'Oman', 'عُمان', '+968', 'OMR', 'gulf', '🇴🇲', 6),
  ('SD', 'Sudan', 'السودان', '+249', 'SDG', 'arab', '🇸🇩', 10),
  ('EG', 'Egypt', 'مصر', '+20', 'EGP', 'arab', '🇪🇬', 11),
  ('JO', 'Jordan', 'الأردن', '+962', 'JOD', 'arab', '🇯🇴', 12),
  ('LB', 'Lebanon', 'لبنان', '+961', null, 'arab', '🇱🇧', 13),
  ('SY', 'Syria', 'سوريا', '+963', null, 'arab', '🇸🇾', 14),
  ('IQ', 'Iraq', 'العراق', '+964', null, 'arab', '🇮🇶', 15),
  ('YE', 'Yemen', 'اليمن', '+967', null, 'arab', '🇾🇪', 16),
  ('PS', 'Palestine', 'فلسطين', '+970', null, 'arab', '🇵🇸', 17),
  ('LY', 'Libya', 'ليبيا', '+218', 'LYD', 'arab', '🇱🇾', 18),
  ('TN', 'Tunisia', 'تونس', '+216', null, 'arab', '🇹🇳', 19),
  ('DZ', 'Algeria', 'الجزائر', '+213', null, 'arab', '🇩🇿', 20),
  ('MA', 'Morocco', 'المغرب', '+212', null, 'arab', '🇲🇦', 21),
  ('MR', 'Mauritania', 'موريتانيا', '+222', null, 'arab', '🇲🇷', 22),
  ('SO', 'Somalia', 'الصومال', '+252', null, 'arab', '🇸🇴', 23),
  ('DJ', 'Djibouti', 'جيبوتي', '+253', null, 'arab', '🇩🇯', 24),
  ('KM', 'Comoros', 'جزر القمر', '+269', null, 'arab', '🇰🇲', 25),
  ('TR', 'Turkey', 'تركيا', '+90', 'TRY', 'turkey', '🇹🇷', 30),
  ('GB', 'United Kingdom', 'المملكة المتحدة', '+44', 'GBP', 'europe', '🇬🇧', 40),
  ('IE', 'Ireland', 'أيرلندا', '+353', 'EUR', 'europe', '🇮🇪', 41),
  ('DE', 'Germany', 'ألمانيا', '+49', 'EUR', 'europe', '🇩🇪', 42),
  ('NL', 'Netherlands', 'هولندا', '+31', 'EUR', 'europe', '🇳🇱', 43),
  ('FR', 'France', 'فرنسا', '+33', 'EUR', 'europe', '🇫🇷', 44),
  ('BE', 'Belgium', 'بلجيكا', '+32', 'EUR', 'europe', '🇧🇪', 45),
  ('IT', 'Italy', 'إيطاليا', '+39', 'EUR', 'europe', '🇮🇹', 46),
  ('SE', 'Sweden', 'السويد', '+46', 'SEK', 'europe', '🇸🇪', 47),
  ('NO', 'Norway', 'النرويج', '+47', 'NOK', 'europe', '🇳🇴', 48),
  ('DK', 'Denmark', 'الدنمارك', '+45', null, 'europe', '🇩🇰', 49),
  ('FI', 'Finland', 'فنلندا', '+358', 'EUR', 'europe', '🇫🇮', 50),
  ('CH', 'Switzerland', 'سويسرا', '+41', null, 'europe', '🇨🇭', 51),
  ('AT', 'Austria', 'النمسا', '+43', 'EUR', 'europe', '🇦🇹', 52),
  ('US', 'United States', 'الولايات المتحدة', '+1', 'USD', 'americas', '🇺🇸', 60),
  ('CA', 'Canada', 'كندا', '+1', 'CAD', 'americas', '🇨🇦', 61),
  ('AU', 'Australia', 'أستراليا', '+61', 'AUD', 'oceania', '🇦🇺', 70),
  ('NZ', 'New Zealand', 'نيوزيلندا', '+64', null, 'oceania', '🇳🇿', 71),
  ('UG', 'Uganda', 'أوغندا', '+256', 'UGX', 'africa', '🇺🇬', 80),
  ('KE', 'Kenya', 'كينيا', '+254', 'KES', 'africa', '🇰🇪', 81),
  ('SS', 'South Sudan', 'جنوب السودان', '+211', null, 'africa', '🇸🇸', 82),
  ('ET', 'Ethiopia', 'إثيوبيا', '+251', null, 'africa', '🇪🇹', 83),
  ('TD', 'Chad', 'تشاد', '+235', null, 'africa', '🇹🇩', 84),
  ('ER', 'Eritrea', 'إريتريا', '+291', null, 'africa', '🇪🇷', 85),
  ('ZA', 'South Africa', 'جنوب أفريقيا', '+27', null, 'africa', '🇿🇦', 86),
  ('NG', 'Nigeria', 'نيجيريا', '+234', null, 'africa', '🇳🇬', 87),
  ('MY', 'Malaysia', 'ماليزيا', '+60', 'MYR', 'asia', '🇲🇾', 90),
  ('CN', 'China', 'الصين', '+86', null, 'asia', '🇨🇳', 91),
  ('IN', 'India', 'الهند', '+91', null, 'asia', '🇮🇳', 92)
on conflict (code) do nothing;

-- Pairs into SDG, enabled, with no rate: the calculator says "rate not available" until an admin enters one.
insert into public.exchange_pairs (from_code, to_code)
select c.code, 'SDG' from public.currencies c where c.code <> 'SDG'
on conflict (from_code, to_code) do nothing;

-- Sudan banking directory.
insert into public.financial_institutions (id, country_code, name_en, name_ar, kind, account_types, sort) values
  ('5a0d0001-0000-4000-8000-000000000001', 'SD', 'Bank of Khartoum (Bankak)', 'بنك الخرطوم (بنكك)', 'bank', array['current', 'savings'], 1),
  ('5a0d0001-0000-4000-8000-000000000002', 'SD', 'Faisal Islamic Bank', 'بنك فيصل الإسلامي', 'bank', array['current', 'savings'], 2),
  ('5a0d0001-0000-4000-8000-000000000003', 'SD', 'Omdurman National Bank', 'بنك أمدرمان الوطني', 'bank', array['current', 'savings'], 3),
  ('5a0d0001-0000-4000-8000-000000000004', 'SD', 'Other Sudanese bank', 'بنك سوداني آخر', 'other', array['current', 'savings'], 4),
  ('5a0d0001-0000-4000-8000-000000000005', 'SD', 'Mobile wallet / other institution', 'محفظة إلكترونية / مؤسسة أخرى', 'wallet', '{}', 5)
on conflict (id) do nothing;

insert into public.institution_account_fields (institution_id, field_key, label_en, label_ar, required, pattern, min_length, max_length, keyboard, sort) values
  ('5a0d0001-0000-4000-8000-000000000001', 'account_holder', 'Account holder name', 'اسم صاحب الحساب', true, null, 2, 120, 'text', 1),
  ('5a0d0001-0000-4000-8000-000000000001', 'account_number', 'Account number', 'رقم الحساب', true, '^[0-9]{6,20}$', 6, 20, 'number', 2),
  ('5a0d0001-0000-4000-8000-000000000001', 'branch', 'Branch', 'الفرع', false, null, null, 80, 'text', 3),
  ('5a0d0001-0000-4000-8000-000000000002', 'account_holder', 'Account holder name', 'اسم صاحب الحساب', true, null, 2, 120, 'text', 1),
  ('5a0d0001-0000-4000-8000-000000000002', 'account_number', 'Account number', 'رقم الحساب', true, '^[0-9]{6,20}$', 6, 20, 'number', 2),
  ('5a0d0001-0000-4000-8000-000000000002', 'branch', 'Branch', 'الفرع', false, null, null, 80, 'text', 3),
  ('5a0d0001-0000-4000-8000-000000000003', 'account_holder', 'Account holder name', 'اسم صاحب الحساب', true, null, 2, 120, 'text', 1),
  ('5a0d0001-0000-4000-8000-000000000003', 'account_number', 'Account number', 'رقم الحساب', true, '^[0-9]{6,20}$', 6, 20, 'number', 2),
  ('5a0d0001-0000-4000-8000-000000000003', 'branch', 'Branch', 'الفرع', false, null, null, 80, 'text', 3),
  ('5a0d0001-0000-4000-8000-000000000004', 'bank_name', 'Bank name', 'اسم البنك', true, null, 2, 80, 'text', 1),
  ('5a0d0001-0000-4000-8000-000000000004', 'account_holder', 'Account holder name', 'اسم صاحب الحساب', true, null, 2, 120, 'text', 2),
  ('5a0d0001-0000-4000-8000-000000000004', 'account_number', 'Account number', 'رقم الحساب', true, '^[0-9]{6,20}$', 6, 20, 'number', 3),
  ('5a0d0001-0000-4000-8000-000000000004', 'branch', 'Branch', 'الفرع', false, null, null, 80, 'text', 4),
  ('5a0d0001-0000-4000-8000-000000000005', 'provider_name', 'Wallet / institution name', 'اسم المحفظة / المؤسسة', true, null, 2, 80, 'text', 1),
  ('5a0d0001-0000-4000-8000-000000000005', 'account_holder', 'Account holder name', 'اسم صاحب الحساب', true, null, 2, 120, 'text', 2),
  ('5a0d0001-0000-4000-8000-000000000005', 'wallet_number', 'Wallet / mobile number', 'رقم المحفظة / الجوال', true, '^[0-9+]{7,15}$', 7, 15, 'phone', 3)
on conflict (institution_id, field_key) do nothing;
