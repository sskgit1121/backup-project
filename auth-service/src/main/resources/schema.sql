CREATE TABLE IF NOT EXISTS public.t_users (
    id BIGSERIAL PRIMARY KEY,
    tenant_id VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    CONSTRAINT uk_users_email_tenant UNIQUE (email, tenant_id)
);

CREATE TABLE IF NOT EXISTS public.t_roles (
    id BIGSERIAL PRIMARY KEY,
    role_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS public.t_permissions (
    id BIGSERIAL PRIMARY KEY,
    permission_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS public.t_user_roles (
    user_id BIGINT NOT NULL REFERENCES public.t_users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES public.t_roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE IF NOT EXISTS public.t_role_permissions (
    role_id BIGINT NOT NULL REFERENCES public.t_roles(id) ON DELETE CASCADE,
    permission_id BIGINT NOT NULL REFERENCES public.t_permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

INSERT INTO public.t_roles (role_name)
VALUES ('ROLE_USER'), ('ROLE_TENANT_ADMIN'), ('ROLE_CASHIER'), ('ROLE_STOCK_CLERK')
ON CONFLICT DO NOTHING;

INSERT INTO public.t_permissions (permission_name)
VALUES
    ('product:read'), ('product:write'),
    ('inventory:read'), ('inventory:write'),
    ('order:read'), ('order:write'),
    ('customer:read'), ('customer:write'),
    ('payment:read'), ('payment:write'),
    ('shipment:read'), ('shipment:write'),
    ('notification:read'), ('notification:write')
ON CONFLICT DO NOTHING;

-- Tenant owner/admin role receives every permission.
INSERT INTO public.t_role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM public.t_roles r, public.t_permissions p
WHERE r.role_name = 'ROLE_TENANT_ADMIN'
ON CONFLICT DO NOTHING;

-- Worker roles: read access across domains plus role-specific writes.
-- Recomputed on every startup so permission changes converge.
DELETE FROM public.t_role_permissions
WHERE role_id IN (SELECT id FROM public.t_roles WHERE role_name IN ('ROLE_USER', 'ROLE_CASHIER', 'ROLE_STOCK_CLERK'));

-- ROLE_USER: orders/products/inventory writes (default worker)
INSERT INTO public.t_role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM public.t_roles r, public.t_permissions p
WHERE r.role_name = 'ROLE_USER'
  AND (p.permission_name LIKE '%:read'
       OR p.permission_name IN ('order:write', 'product:write', 'inventory:write'))
ON CONFLICT DO NOTHING;

-- ROLE_CASHIER: orders, payments and customers writes
INSERT INTO public.t_role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM public.t_roles r, public.t_permissions p
WHERE r.role_name = 'ROLE_CASHIER'
  AND (p.permission_name LIKE '%:read'
       OR p.permission_name IN ('order:write', 'payment:write', 'customer:write'))
ON CONFLICT DO NOTHING;

-- ROLE_STOCK_CLERK: catalog and inventory writes only
INSERT INTO public.t_role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM public.t_roles r, public.t_permissions p
WHERE r.role_name = 'ROLE_STOCK_CLERK'
  AND (p.permission_name LIKE '%:read'
       OR p.permission_name IN ('product:write', 'inventory:write'))
ON CONFLICT DO NOTHING;

-- Lookup indexes: every auth query is tenant-scoped
CREATE INDEX IF NOT EXISTS idx_users_tenant_email ON public.t_users (tenant_id, email);
CREATE INDEX IF NOT EXISTS idx_user_roles_user ON public.t_user_roles (user_id);
CREATE INDEX IF NOT EXISTS idx_role_permissions_role ON public.t_role_permissions (role_id);
