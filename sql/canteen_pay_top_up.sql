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
  values (v_user_id, p_amount, 'top_up', now());
end;
$$;

revoke all on function public.top_up_balance(integer) from public;
grant execute on function public.top_up_balance(integer) to authenticated;

-- Catatan:
-- 1. Jika kolom balance_transactions.type punya CHECK constraint dengan
--    nilai selain 'top_up', sesuaikan nilai pada INSERT di atas.
-- 2. Function ini hanya bisa dipanggil oleh user yang sudah login.
-- 3. Nominal divalidasi lagi di aplikasi (minimal Rp10.000, maksimal Rp1.000.000).
