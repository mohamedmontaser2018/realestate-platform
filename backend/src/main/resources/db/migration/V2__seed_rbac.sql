-- ============================================================================
-- V2: Seed roles, permissions, role-permission mapping and a default admin.
-- Default admin: username "admin" / password "Admin@123" (bcrypt hash below).
-- Default sales agent: username "agent" / password "Agent@123".
-- Change these on any real deployment; they exist for demo/smoke-test use.
-- ============================================================================

INSERT INTO roles (name, description) VALUES
    ('ADMIN', 'Full system access'),
    ('SALES_MANAGER', 'Manages projects, units, reservations and contracts'),
    ('SALES_AGENT', 'Creates reservations and views assigned units'),
    ('FINANCE', 'Manages installments and payments'),
    ('CUSTOMER_SERVICE', 'Manages maintenance requests and documents'),
    ('VIEWER', 'Read-only access');

INSERT INTO permissions (name, description) VALUES
    ('PROJECT_MANAGE', 'Create/update/delete projects, phases, buildings, units'),
    ('PROJECT_VIEW', 'View projects, phases, buildings, units'),
    ('CUSTOMER_MANAGE', 'Create/update customers and brokers'),
    ('CUSTOMER_VIEW', 'View customers and brokers'),
    ('RESERVATION_CREATE', 'Create unit reservations'),
    ('RESERVATION_MANAGE', 'Cancel/confirm reservations'),
    ('RESERVATION_VIEW', 'View reservations'),
    ('CONTRACT_MANAGE', 'Sign and manage contracts'),
    ('CONTRACT_VIEW', 'View contracts and installment schedules'),
    ('PAYMENT_RECORD', 'Record payments against installments'),
    ('PAYMENT_VIEW', 'View payments'),
    ('MAINTENANCE_MANAGE', 'Manage maintenance requests'),
    ('DOCUMENT_MANAGE', 'Upload/manage documents'),
    ('USER_MANAGE', 'Manage users, roles and permissions'),
    ('AUDIT_VIEW', 'View audit logs');

-- ADMIN: everything
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p WHERE r.name = 'ADMIN';

-- SALES_MANAGER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'SALES_MANAGER'
  AND p.name IN ('PROJECT_MANAGE','PROJECT_VIEW','CUSTOMER_MANAGE','CUSTOMER_VIEW',
                 'RESERVATION_CREATE','RESERVATION_MANAGE','RESERVATION_VIEW',
                 'CONTRACT_MANAGE','CONTRACT_VIEW','PAYMENT_VIEW');

-- SALES_AGENT
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'SALES_AGENT'
  AND p.name IN ('PROJECT_VIEW','CUSTOMER_MANAGE','CUSTOMER_VIEW',
                 'RESERVATION_CREATE','RESERVATION_VIEW','CONTRACT_VIEW');

-- FINANCE
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'FINANCE'
  AND p.name IN ('CONTRACT_VIEW','PAYMENT_RECORD','PAYMENT_VIEW','CUSTOMER_VIEW');

-- CUSTOMER_SERVICE
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'CUSTOMER_SERVICE'
  AND p.name IN ('MAINTENANCE_MANAGE','DOCUMENT_MANAGE','CUSTOMER_VIEW','PROJECT_VIEW');

-- VIEWER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'VIEWER'
  AND p.name IN ('PROJECT_VIEW','CUSTOMER_VIEW','RESERVATION_VIEW','CONTRACT_VIEW','PAYMENT_VIEW');

-- Default users (password hashes are bcrypt, cost 10)
INSERT INTO users (username, email, password_hash, full_name, enabled)
VALUES
    ('admin', 'admin@realestate.local', '$2b$10$LunsZGheFiY6w1AhS47b..1F35XP7kxuLbYg7n4SX/EM8Hq/F7IUW', 'Platform Administrator', TRUE),
    ('agent', 'agent@realestate.local', '$2b$10$OZIks19bpBsaeuU5C8qlx.Za0HhIyLb3kVm3pT2jAyjDWd9O2mgtq', 'Default Sales Agent', TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ADMIN';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'agent' AND r.name = 'SALES_AGENT';
