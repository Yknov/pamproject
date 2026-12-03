# Supabase Setup — CanteenKu

Sumber utama SQL: [`../sql/schema.sql`](../sql/schema.sql). File ini berisi salinan script yang sama beserta petunjuk pemakaian dan pemetaan ke model Kotlin.

> Scope script ini mengikuti README: **profil/auth, stand, katalog menu + upload gambar, rating/ulasan, dan orders**. Tabel `wallets` serta `balance_transactions` untuk modul CanteenPay sudah tersedia di project dan tidak dibuat ulang oleh script ini.

## Cara pakai

1. Buka Supabase Dashboard project CanteenKu.
2. Masuk ke **SQL Editor → New query**.
3. Salin seluruh isi `sql/schema.sql` (atau blok SQL di bawah) ke editor.
4. Klik **Run**.
5. Daftarkan user lewat Supabase Auth.
6. Untuk memberi hak admin, jalankan query di bagian [Promosi admin](#promosi-admin).

Script ini aman dijalankan ulang (`create table if not exists`, `drop policy if exists`, `on conflict do nothing`).

## Koneksi dari Android

Kredensial dibaca dari `local.properties` atau `.env` (keduanya sudah masuk `.gitignore`) dan diekspose sebagai `BuildConfig.SUPABASE_URL` / `BuildConfig.SUPABASE_ANON_KEY`.

1. Salin `local.properties.example` menjadi `local.properties`, lalu isi `supabase.url` dan `supabase.anonKey`.
   Alternatif: salin `.env.example` menjadi `.env`, lalu isi `SUPABASE_URL` dan `SUPABASE_ANON_KEY`.
2. Nilai di Supabase Dashboard → **Project Settings → API**.
3. Jalankan Gradle Sync, lalu build/install seperti biasa.

Jika kredensial belum diisi atau masih berupa placeholder, aplikasi otomatis memakai repository dummy supaya tetap bisa dijalankan. Jika sudah diisi, repository Supabase yang dipakai.

### Auth

Login, register, dan logout sudah memakai Supabase Auth (`auth-kt`):

- `signUp` mengirim `name` sebagai user metadata. Trigger `handle_new_user()` membuat baris di `public.profiles` otomatis.
- `signIn` membaca `name` dan `role` dari `public.profiles` berdasarkan `id` user Supabase untuk mengisi `UserSession` (menentukan home admin/user). Filter memakai `id`, bukan email hasil ketikan, agar perbedaan huruf besar/kecil tidak membuat profil terlewat.
- `signOut` menghapus session di perangkat.
- Session disimpan lokal oleh SDK dan di-refresh otomatis.
- Saat aplikasi dibuka, session dipulihkan lebih dulu. Selama pengecekan berlangsung, tampilkan indikator loading singkat; setelah selesai, navigasi otomatis ke beranda sesuai role (atau tetap di Login jika belum login).

Catatan: jika **Confirm email** aktif di Supabase, user harus verifikasi email sebelum bisa login. Nonaktifkan opsi tersebut di Dashboard → **Authentication → Providers → Email** untuk alur demo tanpa verifikasi.

### Katalog & ulasan

Katalog dan ulasan bisa **membaca** `catalog_menu` / `review_feed` dan **menulis** ke tabel dasarnya:

- `saveMenu` / `deleteMenu` menulis ke `public.menus` (akses admin dijaga RLS). Form menu admin memakai dropdown stand yang dibaca dari `public.stands`; stand dibuat otomatis jika nama belum ada, dan harga seperti `Rp18.000` diubah menjadi `18000`.
- `submitReview` menulis ke `public.reviews` dengan `author_id` dari Supabase Auth; `author_name` diisi otomatis oleh trigger `reviews_set_author`.
- Gambar saat ini masih disimpan sebagai teks URI. Upload beneran ke bucket `menu-images` belum diimplementasikan.

### CanteenPay (saldo)

Layar saldo membaca data milik user yang sedang login:

- `public.wallets` → `user_id`, `balance` (Rupiah), `updated_at`.
- `public.balance_transactions` → `id`, `user_id`, `amount`, `type`, `created_at`, `order_id`.

Alur layarnya: `Balance` (saldo + riwayat) → `TopUp` (form nominal/metode) dan `MutationDetail/{transactionId}` (rincian mutasi masuk/keluar).

`SupabaseBalanceRepository` memfilter `user_id` dari sesi Supabase Auth. Jika wallet belum ada, saldo ditampilkan `Rp0` dan riwayat kosong.

### Top up CanteenPay

Tombol **Top Up** membuka route `TopUp`. Aplikasi memanggil RPC `top_up_balance(p_amount)` karena RLS menolak insert/update langsung ke `wallets` dari client.

Jalankan script berikut sekali di SQL Editor:

[`../sql/canteen_pay_top_up.sql`](../sql/canteen_pay_top_up.sql)

Function tersebut:

- memvalidasi `auth.uid()` (harus login),
- menolak nominal `<= 0`,
- menambah `wallets.balance` (membuat baris wallet jika belum ada),
- mencatat mutasi baru di `balance_transactions` dengan tipe `topup`,
- menambahkan policy RLS agar user bisa membaca wallet dan transaksinya sendiri.

CHECK constraint `balance_transactions_type_check` di project ini memakai nilai `topup`, `spend`, dan `refund`. Jika project lain memakai nilai berbeda, sesuaikan nilai pada `INSERT` di script. Nominal divalidasi juga di aplikasi: minimal Rp10.000 dan maksimal Rp1.000.000.

## Struktur tabel

| Tabel | Fungsi | Catatan |
|---|---|---|
| `public.profiles` | Profil user | `id` merujuk `auth.users`; `role` = `user`/`admin` |
| `public.stands` | Daftar stand kantin | Nama stand unik |
| `public.menus` | Katalog menu | `price` dalam Rupiah; `image_uri` URL gambar |
| `public.reviews` | Rating & ulasan | `stars` 1–5; `author_name` diisi otomatis dari profil |
| `public.wallets` | Saldo CanteenPay per user | Sudah tersedia; `balance` dalam Rupiah |
| `public.balance_transactions` | Riwayat top up/pembayaran | Sudah tersedia; `amount` disimpan positif dan arahnya ditentukan `type` (`topup`/`spend`/`refund`) |

View siap pakai:

- `public.catalog_menu` → `Menu(id, name, stand, price, category, description, imageUri)`
- `public.review_feed` → `Review(id, dish, author, stars, comment)`

`price` di-cast ke `text` di view supaya sesuai `price: String` di Kotlin.

## Aturan akses (RLS)

- Katalog, stand, dan ulasan: bisa dibaca oleh `anon` dan `authenticated`.
- Menu & stand: hanya `admin` yang bisa tambah/ubah/hapus.
- Ulasan: user bisa buat/ubah/hapus ulasannya sendiri; admin bisa semuanya.
- Profil: user hanya bisa lihat & ubah profilnya sendiri; admin bisa lihat semua.
- User biasa tidak bisa mengubah `role` dirinya sendiri (dijaga trigger `guard_profile_role`).
- Wallet & transaksi saldo: user hanya boleh membaca data miliknya sendiri (`auth.uid() = user_id`). Penulisan saldo sebaiknya lewat RPC/Edge Function yang memvalidasi `auth.uid()`, bukan update langsung dari client.

## Storage

Bucket public `menu-images` dibuat otomatis. Format URL gambar:

```text
https://<project-id>.supabase.co/storage/v1/object/public/menu-images/<path-file>
```

Upload/ubah/hapus gambar hanya untuk `admin`; baca gambar boleh untuk semua.

## Promosi admin

Setelah user register, jalankan di SQL Editor:

```sql
update public.profiles
set role = 'admin'
where email = 'admin@canteenku.id';
```

Trigger `guard_profile_role` memperbolehkan perubahan role dari SQL Editor (`auth.uid()` bernilai null di sana).

## SQL lengkap

```sql
-- ============================================================
-- CanteenKu — Supabase schema
-- Cara pakai: Supabase Dashboard -> SQL Editor -> New query -> paste -> Run
-- Scope: profil/auth, stand, katalog menu + gambar, rating/ulasan
-- ============================================================

-- ------------------------------------------------------------
-- 1. Tabel
-- ------------------------------------------------------------

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  email text not null unique,
  name text not null,
  phone text not null default '',
  role text not null default 'user' check (role in ('user', 'admin')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.stands (
  id uuid primary key default gen_random_uuid(),
  name text not null unique,
  description text not null default '',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.menus (
  id uuid primary key default gen_random_uuid(),
  name text not null,
  stand_id uuid not null references public.stands(id) on delete cascade,
  price integer not null check (price >= 0),
  category text not null default 'Lainnya',
  description text not null default '',
  image_uri text,
  is_available boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (stand_id, name)
);

create table if not exists public.reviews (
  id uuid primary key default gen_random_uuid(),
  menu_id uuid not null references public.menus(id) on delete cascade,
  author_id uuid references public.profiles(id) on delete set null,
  author_name text not null,
  stars integer not null check (stars between 1 and 5),
  comment text not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index if not exists menus_stand_id_idx on public.menus(stand_id);
create index if not exists reviews_menu_id_idx on public.reviews(menu_id);
create index if not exists reviews_author_id_idx on public.reviews(author_id);

-- ------------------------------------------------------------
-- 2. Fungsi & trigger
-- ------------------------------------------------------------

create or replace function public.set_updated_at()
returns trigger
language plpgsql
as $$
begin
  new.updated_at = now();
  return new;
end;
$$;

drop trigger if exists profiles_set_updated_at on public.profiles;
create trigger profiles_set_updated_at
before update on public.profiles
for each row execute function public.set_updated_at();

drop trigger if exists stands_set_updated_at on public.stands;
create trigger stands_set_updated_at
before update on public.stands
for each row execute function public.set_updated_at();

drop trigger if exists menus_set_updated_at on public.menus;
create trigger menus_set_updated_at
before update on public.menus
for each row execute function public.set_updated_at();

drop trigger if exists reviews_set_updated_at on public.reviews;
create trigger reviews_set_updated_at
before update on public.reviews
for each row execute function public.set_updated_at();

-- Cek role admin. SECURITY DEFINER supaya tidak terkena RLS berulang.
create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select exists (
    select 1
    from public.profiles p
    where p.id = auth.uid() and p.role = 'admin'
  );
$$;

-- Buat profil otomatis saat user register via Supabase Auth.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  insert into public.profiles (id, email, name, phone, role)
  values (
    new.id,
    new.email,
    coalesce(
      nullif(new.raw_user_meta_data ->> 'name', ''),
      nullif(split_part(coalesce(new.email, ''), '@', 1), ''),
      'Pengguna'
    ),
    coalesce(new.raw_user_meta_data ->> 'phone', ''),
    'user'
  )
  on conflict (id) do nothing;

  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
after insert on auth.users
for each row execute function public.handle_new_user();

-- Nama penulis ulasan diambil dari profil, bukan dipercaya dari client.
create or replace function public.set_review_author()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  if new.author_id is not null then
    select p.name
    into new.author_name
    from public.profiles p
    where p.id = new.author_id;

    if new.author_name is null then
      raise exception 'Profil penulis tidak ditemukan';
    end if;
  end if;

  return new;
end;
$$;

drop trigger if exists reviews_set_author on public.reviews;
create trigger reviews_set_author
before insert or update of author_id, author_name on public.reviews
for each row execute function public.set_review_author();

-- User biasa tidak bisa mengubah role dirinya sendiri.
-- auth.uid() null = dijalankan dari SQL Editor, boleh untuk promosi admin.
create or replace function public.guard_profile_role()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  if auth.uid() is not null
     and not public.is_admin()
     and new.role is distinct from old.role then
    new.role := old.role;
  end if;

  return new;
end;
$$;

drop trigger if exists profiles_guard_role on public.profiles;
create trigger profiles_guard_role
before update on public.profiles
for each row execute function public.guard_profile_role();

-- ------------------------------------------------------------
-- 3. Row Level Security
-- ------------------------------------------------------------

alter table public.profiles enable row level security;
alter table public.stands   enable row level security;
alter table public.menus    enable row level security;
alter table public.reviews  enable row level security;

-- Profil: hanya pemiliknya / admin yang bisa lihat & ubah.
drop policy if exists "profile_select_own_or_admin" on public.profiles;
create policy "profile_select_own_or_admin"
on public.profiles for select to authenticated
using (id = auth.uid() or public.is_admin());

drop policy if exists "profile_update_own_or_admin" on public.profiles;
create policy "profile_update_own_or_admin"
on public.profiles for update to authenticated
using (id = auth.uid() or public.is_admin())
with check (id = auth.uid() or public.is_admin());

-- Stand & menu: boleh dibaca semua, ditulis admin saja.
drop policy if exists "stand_select_public" on public.stands;
create policy "stand_select_public"
on public.stands for select to anon, authenticated
using (true);

drop policy if exists "stand_write_admin" on public.stands;
create policy "stand_write_admin"
on public.stands for all to authenticated
using (public.is_admin())
with check (public.is_admin());

drop policy if exists "menu_select_public" on public.menus;
create policy "menu_select_public"
on public.menus for select to anon, authenticated
using (true);

drop policy if exists "menu_write_admin" on public.menus;
create policy "menu_write_admin"
on public.menus for all to authenticated
using (public.is_admin())
with check (public.is_admin());

-- Ulasan: boleh dibaca semua; dibuat/diubah/dihapus penulisnya atau admin.
drop policy if exists "review_select_public" on public.reviews;
create policy "review_select_public"
on public.reviews for select to anon, authenticated
using (true);

drop policy if exists "review_insert_owner_or_admin" on public.reviews;
create policy "review_insert_owner_or_admin"
on public.reviews for insert to authenticated
with check (author_id = auth.uid() or public.is_admin());

drop policy if exists "review_update_owner_or_admin" on public.reviews;
create policy "review_update_owner_or_admin"
on public.reviews for update to authenticated
using (author_id = auth.uid() or public.is_admin())
with check (author_id = auth.uid() or public.is_admin());

drop policy if exists "review_delete_owner_or_admin" on public.reviews;
create policy "review_delete_owner_or_admin"
on public.reviews for delete to authenticated
using (author_id = auth.uid() or public.is_admin());

-- ------------------------------------------------------------
-- 4. Storage bucket untuk gambar menu
-- ------------------------------------------------------------

insert into storage.buckets (id, name, public)
values ('menu-images', 'menu-images', true)
on conflict (id) do update set public = true;

drop policy if exists "menu_images_public_read" on storage.objects;
create policy "menu_images_public_read"
on storage.objects for select to public
using (bucket_id = 'menu-images');

drop policy if exists "menu_images_admin_insert" on storage.objects;
create policy "menu_images_admin_insert"
on storage.objects for insert to authenticated
with check (bucket_id = 'menu-images' and public.is_admin());

drop policy if exists "menu_images_admin_update" on storage.objects;
create policy "menu_images_admin_update"
on storage.objects for update to authenticated
using (bucket_id = 'menu-images' and public.is_admin())
with check (bucket_id = 'menu-images' and public.is_admin());

drop policy if exists "menu_images_admin_delete" on storage.objects;
create policy "menu_images_admin_delete"
on storage.objects for delete to authenticated
using (bucket_id = 'menu-images' and public.is_admin());

-- ------------------------------------------------------------
-- 5. View yang siap dipetakan ke model Kotlin
-- ------------------------------------------------------------

drop view if exists public.catalog_menu;
create view public.catalog_menu as
select
  m.id,
  m.name,
  s.name as stand,
  m.price::text as price,
  m.category,
  m.description,
  m.image_uri as image_uri,
  coalesce(round(avg(r.stars)::numeric, 1), 0.0) as average_rating,
  count(r.id) as review_count
from public.menus m
join public.stands s on s.id = m.stand_id
left join public.reviews r on r.menu_id = m.id
where m.is_available
group by
  m.id, m.name, s.name, m.price,
  m.category, m.description, m.image_uri, m.is_available;

drop view if exists public.review_feed;
create view public.review_feed as
select
  r.id,
  m.name as dish,
  r.author_name as author,
  r.stars,
  r.comment,
  r.created_at
from public.reviews r
join public.menus m on m.id = r.menu_id;

grant usage on schema public to anon, authenticated;

grant select on public.stands, public.menus, public.reviews to anon;

grant select, insert, update, delete
on public.stands, public.menus, public.reviews
to authenticated;

grant select, update on public.profiles to authenticated;

grant select on public.catalog_menu, public.review_feed to anon, authenticated;

grant execute on function public.is_admin() to anon, authenticated;

-- ------------------------------------------------------------
-- 6. Data contoh
-- ------------------------------------------------------------

insert into public.stands (name, description)
values
  ('Stand A', 'Makanan utama'),
  ('Stand B', 'Minuman dan snack')
on conflict (name) do nothing;

insert into public.menus
  (name, stand_id, price, category, description, image_uri)
select
  m.name, s.id, m.price, m.category, m.description, m.image_uri
from (
  values
    ('Nasi Goreng',  'Stand A', 18000, 'Makanan', 'Nasi goreng telur', null::text),
    ('Ayam Bakar',   'Stand A', 22000, 'Makanan', 'Ayam bakar kecap',  null::text),
    ('Es Teh Manis', 'Stand B',  5000, 'Minuman', 'Es teh manis',       null::text)
) as m(name, stand, price, category, description, image_uri)
join public.stands s on s.name = m.stand
on conflict (stand_id, name) do nothing;

insert into public.reviews
  (menu_id, author_id, author_name, stars, comment)
select
  m.id, null::uuid, 'Pengguna Contoh', 5, 'Enak dan porsinya cukup.'
from public.menus m
where m.name = 'Nasi Goreng'
  and not exists (
    select 1
    from public.reviews r
    where r.menu_id = m.id and r.author_name = 'Pengguna Contoh'
  );

-- ------------------------------------------------------------
-- 7. Cara jadikan user menjadi admin
--    Jalankan setelah user register lewat Supabase Auth:
-- ------------------------------------------------------------
-- update public.profiles
-- set role = 'admin'
-- where email = 'admin@canteenku.id';
```
