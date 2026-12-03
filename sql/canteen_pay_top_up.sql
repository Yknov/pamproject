-- ============================================================
-- CanteenKu — RPC top up CanteenPay
-- Jalankan di Supabase Dashboard -> SQL Editor -> New query -> Run.
--
-- RLS menolak insert/update langsung ke wallets dari client, jadi
-- penambahan saldo harus lewat function security definer yang
-- memvalidasi auth.uid().
-- ============================================================

create or replace function public.top_up_balance(p_amount integer)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_user_id uuid := auth.uid();
begin
  if v_user_id is null then
    raise exception 'Sesi login tidak ditemukan.';
  end if;

  if p_amount is null or p_amount <= 0 then
    raise exception 'Nominal top up tidak valid.';
  end if;

  update public.wallets
  set balance = balance + p_amount,
      updated_at = now()
  where user_id = v_user_id;

  if not found then
    insert into public.wallets (user_id, balance, updated_at)
    values (v_user_id, p_amount, now());
  end if;

  insert into public.balance_transactions (user_id, amount, type, created_at)
  values (v_user_id, p_amount, 'topup', now());
end;
$$;

revoke all on function public.top_up_balance(integer) from public;
grant execute on function public.top_up_balance(integer) to authenticated;

-- ============================================================
-- Akses baca untuk user yang login.
-- Tanpa policy SELECT, RPC tetap bisa menulis tetapi aplikasi tidak
-- bisa membaca wallet/transaksi miliknya sendiri.
-- ============================================================

alter table public.wallets enable row level security;
alter table public.balance_transactions enable row level security;

drop policy if exists "wallets_select_own" on public.wallets;
create policy "wallets_select_own"
on public.wallets
for select
to authenticated
using (auth.uid() = user_id);

drop policy if exists "balance_transactions_select_own" on public.balance_transactions;
create policy "balance_transactions_select_own"
on public.balance_transactions
for select
to authenticated
using (auth.uid() = user_id);

grant select on public.wallets to authenticated;
grant select on public.balance_transactions to authenticated;

-- Catatan:
-- 1. CHECK constraint balance_transactions_type_check di project ini
--    memakai nilai 'topup', 'spend', dan 'refund'. Jika project lain
--    memakai nilai berbeda, sesuaikan nilai pada INSERT di atas.
-- 2. CHECK constraint balance_transactions_amount_check adalah amount > 0.
--    Karena itu pembayaran disimpan positif dengan type 'spend'; aplikasi
--    menormalkannya menjadi nominal negatif saat ditampilkan.
-- 3. Function ini hanya bisa dipanggil oleh user yang sudah login.
-- 4. Nominal divalidasi lagi di aplikasi (minimal Rp10.000, maksimal Rp1.000.000).
