-- ============================================================
-- CANTEEN APP
-- DATABASE MIGRATION - EXISTING SUPABASE DATABASE
-- Safe approach: preserve existing data
-- ============================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ============================================================
-- 1. EXISTING TABLES
-- profiles, stands, menus, reviews, wallets,
-- balance_transactions
-- Tidak dibuat ulang karena sudah tersedia.
-- ============================================================


-- ============================================================
-- 2. ORDERS
-- Modul: Pemesanan & Status Antrean
-- ============================================================

CREATE TABLE IF NOT EXISTS public.orders (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id uuid NOT NULL
        REFERENCES public.profiles(id),

    stand_id uuid NOT NULL
        REFERENCES public.stands(id),

    queue_number integer,

    total_amount integer NOT NULL DEFAULT 0
        CHECK (total_amount >= 0),

    status text NOT NULL DEFAULT 'pending'
        CHECK (status IN (
            'pending',
            'confirmed',
            'preparing',
            'ready',
            'completed',
            'cancelled'
        )),

    payment_method text NOT NULL DEFAULT 'cash'
        CHECK (payment_method IN ('cash', 'wallet')),

    payment_status text NOT NULL DEFAULT 'unpaid'
        CHECK (payment_status IN ('unpaid', 'paid', 'refunded')),

    notes text NOT NULL DEFAULT '',

    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT unique_stand_queue
        UNIQUE (stand_id, queue_number)
);


-- ============================================================
-- 3. ORDER ITEMS
-- Modul: Detail Pemesanan
-- ============================================================

CREATE TABLE IF NOT EXISTS public.order_items (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),

    order_id uuid NOT NULL
        REFERENCES public.orders(id) ON DELETE CASCADE,

    menu_id uuid NOT NULL
        REFERENCES public.menus(id),

    quantity integer NOT NULL CHECK (quantity > 0),

    unit_price integer NOT NULL CHECK (unit_price >= 0),

    subtotal integer NOT NULL CHECK (subtotal >= 0),

    created_at timestamptz NOT NULL DEFAULT now()
);


-- ============================================================
-- 4. FAVORITES
-- Modul: Menu Favorit
-- ============================================================

CREATE TABLE IF NOT EXISTS public.favorites (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id uuid NOT NULL
        REFERENCES public.profiles(id) ON DELETE CASCADE,

    menu_id uuid NOT NULL
        REFERENCES public.menus(id) ON DELETE CASCADE,

    created_at timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT unique_user_favorite
        UNIQUE (user_id, menu_id)
);


-- ============================================================
-- 5. SUBSCRIPTIONS
-- Modul: Langganan Stand Kantin
-- ============================================================

CREATE TABLE IF NOT EXISTS public.subscriptions (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id uuid NOT NULL
        REFERENCES public.profiles(id) ON DELETE CASCADE,

    stand_id uuid NOT NULL
        REFERENCES public.stands(id) ON DELETE CASCADE,

    status text NOT NULL DEFAULT 'active'
        CHECK (status IN ('active', 'cancelled')),

    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT unique_user_subscription
        UNIQUE (user_id, stand_id)
);


-- ============================================================
-- 6. BALANCE TRANSACTIONS
-- Penyesuaian: Menghubungkan transaksi dengan pesanan
-- ============================================================

ALTER TABLE public.balance_transactions
ADD COLUMN IF NOT EXISTS order_id uuid;

-- Tambahkan foreign key jika belum tersedia.

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'balance_transactions_order_id_fkey'
          AND conrelid = 'public.balance_transactions'::regclass
    ) THEN
        ALTER TABLE public.balance_transactions
        ADD CONSTRAINT balance_transactions_order_id_fkey
        FOREIGN KEY (order_id)
        REFERENCES public.orders(id)
        ON DELETE SET NULL;
    END IF;
END;
$$;


-- ============================================================
-- 7. UNIQUE REVIEW
-- Satu user hanya satu review per menu
-- ============================================================

CREATE UNIQUE INDEX IF NOT EXISTS unique_user_menu_review
ON public.reviews(menu_id, author_id)
WHERE author_id IS NOT NULL;


-- ============================================================
-- 8. UPDATED_AT FUNCTION
-- ============================================================

CREATE OR REPLACE FUNCTION public.set_updated_at()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$;


-- ============================================================
-- 9. UPDATED_AT TRIGGERS
-- Drop and recreate agar aman dijalankan ulang
-- ============================================================

DROP TRIGGER IF EXISTS set_profiles_updated_at
ON public.profiles;

CREATE TRIGGER set_profiles_updated_at
BEFORE UPDATE ON public.profiles
FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


DROP TRIGGER IF EXISTS set_stands_updated_at
ON public.stands;

CREATE TRIGGER set_stands_updated_at
BEFORE UPDATE ON public.stands
FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


DROP TRIGGER IF EXISTS set_menus_updated_at
ON public.menus;

CREATE TRIGGER set_menus_updated_at
BEFORE UPDATE ON public.menus
FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


DROP TRIGGER IF EXISTS set_reviews_updated_at
ON public.reviews;

CREATE TRIGGER set_reviews_updated_at
BEFORE UPDATE ON public.reviews
FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


DROP TRIGGER IF EXISTS set_wallets_updated_at
ON public.wallets;

CREATE TRIGGER set_wallets_updated_at
BEFORE UPDATE ON public.wallets
FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


DROP TRIGGER IF EXISTS set_orders_updated_at
ON public.orders;

CREATE TRIGGER set_orders_updated_at
BEFORE UPDATE ON public.orders
FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


DROP TRIGGER IF EXISTS set_subscriptions_updated_at
ON public.subscriptions;

CREATE TRIGGER set_subscriptions_updated_at
BEFORE UPDATE ON public.subscriptions
FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


-- ============================================================
-- 10. INDEXES
-- ============================================================

CREATE INDEX IF NOT EXISTS idx_menus_stand_id
ON public.menus(stand_id);

CREATE INDEX IF NOT EXISTS idx_reviews_menu_id
ON public.reviews(menu_id);

CREATE INDEX IF NOT EXISTS idx_reviews_author_id
ON public.reviews(author_id);

CREATE INDEX IF NOT EXISTS idx_orders_user_id
ON public.orders(user_id);

CREATE INDEX IF NOT EXISTS idx_orders_stand_id
ON public.orders(stand_id);

CREATE INDEX IF NOT EXISTS idx_orders_status
ON public.orders(status);

CREATE INDEX IF NOT EXISTS idx_orders_created_at
ON public.orders(created_at DESC);

CREATE INDEX IF NOT EXISTS idx_order_items_order_id
ON public.order_items(order_id);

CREATE INDEX IF NOT EXISTS idx_order_items_menu_id
ON public.order_items(menu_id);

CREATE INDEX IF NOT EXISTS idx_favorites_user_id
ON public.favorites(user_id);

CREATE INDEX IF NOT EXISTS idx_subscriptions_user_id
ON public.subscriptions(user_id);

CREATE INDEX IF NOT EXISTS idx_subscriptions_stand_id
ON public.subscriptions(stand_id);

CREATE INDEX IF NOT EXISTS idx_balance_transactions_user_id
ON public.balance_transactions(user_id);

CREATE INDEX IF NOT EXISTS idx_balance_transactions_order_id
ON public.balance_transactions(order_id);

CREATE INDEX IF NOT EXISTS idx_balance_transactions_created_at
ON public.balance_transactions(created_at DESC);


-- ============================================================
-- 11. ENABLE RLS
-- Tidak mengubah policy yang sudah ada.
-- ============================================================

ALTER TABLE public.orders ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.order_items ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.favorites ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.subscriptions ENABLE ROW LEVEL SECURITY;


-- ============================================================
-- MIGRATION COMPLETED
-- ============================================================