-- ============================================================
-- CanteenKu — RLS Policy untuk Modul Menu Favorit (favorites)
-- Jalankan di Supabase Dashboard -> SQL Editor -> New query -> Run.
--
-- Tabel public.favorites dibuat oleh sql/schema.sql dengan RLS aktif,
-- sehingga client memerlukan policy SELECT, INSERT, dan DELETE
-- khusus untuk baris milik user yang sedang login (auth.uid() = user_id).
-- ============================================================

alter table public.favorites enable row level security;

drop policy if exists "favorites_select_own" on public.favorites;
create policy "favorites_select_own"
on public.favorites
for select
to authenticated
using (auth.uid() = user_id);

drop policy if exists "favorites_insert_own" on public.favorites;
create policy "favorites_insert_own"
on public.favorites
for insert
to authenticated
with check (auth.uid() = user_id);

drop policy if exists "favorites_delete_own" on public.favorites;
create policy "favorites_delete_own"
on public.favorites
for delete
to authenticated
using (auth.uid() = user_id);

grant select, insert, delete on public.favorites to authenticated;
