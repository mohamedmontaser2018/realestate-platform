-- ============================================================================
-- V1: Core schema - RBAC, audit log, and the real-estate business hierarchy.
-- Every business table carries the standard audit columns:
--   id, created_at, created_by, updated_at, updated_by, status, version
-- For units / reservations / contracts / installments the "status" column
-- doubles as the domain workflow status (documented per-table below) rather
-- than a generic ACTIVE/INACTIVE lifecycle flag.
-- ============================================================================

-- ---------------------------------------------------------------------------
-- RBAC
-- ---------------------------------------------------------------------------
CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(150) NOT NULL,
    phone         VARCHAR(30),
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by    BIGINT,
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_by    BIGINT,
    status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    version       BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE roles (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by  BIGINT,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by  BIGINT,
    status      VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version     BIGINT      NOT NULL DEFAULT 0
);

CREATE TABLE permissions (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by  BIGINT,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by  BIGINT,
    status      VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version     BIGINT      NOT NULL DEFAULT 0
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE role_permissions (
    role_id       BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id BIGINT NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- ---------------------------------------------------------------------------
-- Audit log (append-only; not itself audit-columned)
-- ---------------------------------------------------------------------------
CREATE TABLE audit_logs (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT,
    entity     VARCHAR(80) NOT NULL,
    entity_id  BIGINT,
    action     VARCHAR(30) NOT NULL,
    old_value  TEXT,
    new_value  TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_audit_logs_entity ON audit_logs (entity, entity_id);
CREATE INDEX idx_audit_logs_user ON audit_logs (user_id);

-- ---------------------------------------------------------------------------
-- Project hierarchy: real_estate_projects -> phases -> buildings -> units
-- ---------------------------------------------------------------------------
CREATE TABLE real_estate_projects (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    description TEXT,
    location    VARCHAR(255),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by  BIGINT,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by  BIGINT,
    status      VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version     BIGINT      NOT NULL DEFAULT 0
);

CREATE TABLE phases (
    id         BIGSERIAL PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES real_estate_projects(id),
    name       VARCHAR(150) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by BIGINT,
    status     VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version    BIGINT      NOT NULL DEFAULT 0
);
CREATE INDEX idx_phases_project ON phases (project_id);

CREATE TABLE buildings (
    id         BIGSERIAL PRIMARY KEY,
    phase_id   BIGINT NOT NULL REFERENCES phases(id),
    name       VARCHAR(150) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by BIGINT,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by BIGINT,
    status     VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version    BIGINT      NOT NULL DEFAULT 0
);
CREATE INDEX idx_buildings_phase ON buildings (phase_id);

-- units.status is the workflow status: AVAILABLE | RESERVED | SOLD | BLOCKED
CREATE TABLE units (
    id          BIGSERIAL PRIMARY KEY,
    building_id BIGINT NOT NULL REFERENCES buildings(id),
    unit_number VARCHAR(30)  NOT NULL,
    unit_type   VARCHAR(50),
    area        NUMERIC(10,2),
    floor       INT,
    price       NUMERIC(14,2) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by  BIGINT,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by  BIGINT,
    status      VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    version     BIGINT      NOT NULL DEFAULT 0,
    UNIQUE (building_id, unit_number)
);
CREATE INDEX idx_units_building ON units (building_id);
CREATE INDEX idx_units_status ON units (status);

-- ---------------------------------------------------------------------------
-- Customer side: customers -> reservations -> contracts -> installments -> payments
-- ---------------------------------------------------------------------------
CREATE TABLE customers (
    id              BIGSERIAL PRIMARY KEY,
    customer_number VARCHAR(30) NOT NULL UNIQUE,
    name            VARCHAR(150) NOT NULL,
    email           VARCHAR(150),
    phone           VARCHAR(30),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by      BIGINT,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      BIGINT,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version         BIGINT      NOT NULL DEFAULT 0
);

CREATE TABLE brokers (
    id             BIGSERIAL PRIMARY KEY,
    name           VARCHAR(150) NOT NULL,
    email          VARCHAR(150),
    phone          VARCHAR(30),
    license_number VARCHAR(50),
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by     BIGINT,
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by     BIGINT,
    status         VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version        BIGINT      NOT NULL DEFAULT 0
);

-- reservations.status: PENDING | CONFIRMED | CANCELLED | CONVERTED
CREATE TABLE reservations (
    id                 BIGSERIAL PRIMARY KEY,
    customer_id        BIGINT NOT NULL REFERENCES customers(id),
    unit_id            BIGINT NOT NULL REFERENCES units(id),
    broker_id          BIGINT REFERENCES brokers(id),
    reservation_date   TIMESTAMPTZ NOT NULL DEFAULT now(),
    reservation_amount NUMERIC(14,2) NOT NULL,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by         BIGINT,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by         BIGINT,
    status             VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    version             BIGINT      NOT NULL DEFAULT 0
);
CREATE INDEX idx_reservations_unit ON reservations (unit_id);
CREATE INDEX idx_reservations_customer ON reservations (customer_id);

-- contracts.status: ACTIVE | CANCELLED | COMPLETED
CREATE TABLE contracts (
    id             BIGSERIAL PRIMARY KEY,
    contract_number VARCHAR(40) NOT NULL UNIQUE,
    reservation_id BIGINT NOT NULL UNIQUE REFERENCES reservations(id),
    contract_date  DATE NOT NULL,
    total_amount   NUMERIC(14,2) NOT NULL,
    down_payment   NUMERIC(14,2) NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by     BIGINT,
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by     BIGINT,
    status         VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version        BIGINT      NOT NULL DEFAULT 0
);

-- installments.status: UNPAID | PARTIALLY_PAID | PAID
CREATE TABLE installments (
    id                 BIGSERIAL PRIMARY KEY,
    contract_id        BIGINT NOT NULL REFERENCES contracts(id),
    installment_number INT NOT NULL,
    due_date           DATE NOT NULL,
    amount             NUMERIC(14,2) NOT NULL,
    paid_amount        NUMERIC(14,2) NOT NULL DEFAULT 0,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by         BIGINT,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by         BIGINT,
    status             VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    version            BIGINT      NOT NULL DEFAULT 0,
    UNIQUE (contract_id, installment_number)
);
CREATE INDEX idx_installments_contract ON installments (contract_id);

CREATE TABLE payments (
    id               BIGSERIAL PRIMARY KEY,
    installment_id   BIGINT NOT NULL REFERENCES installments(id),
    payment_date     TIMESTAMPTZ NOT NULL DEFAULT now(),
    amount           NUMERIC(14,2) NOT NULL,
    payment_method   VARCHAR(30) NOT NULL,
    reference_number VARCHAR(80),
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by       BIGINT,
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by       BIGINT,
    status           VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version          BIGINT      NOT NULL DEFAULT 0
);
CREATE INDEX idx_payments_installment ON payments (installment_id);

-- ---------------------------------------------------------------------------
-- Ancillary
-- ---------------------------------------------------------------------------
CREATE TABLE maintenance_requests (
    id          BIGSERIAL PRIMARY KEY,
    unit_id     BIGINT NOT NULL REFERENCES units(id),
    customer_id BIGINT REFERENCES customers(id),
    description TEXT NOT NULL,
    priority    VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by  BIGINT,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by  BIGINT,
    status      VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    version     BIGINT      NOT NULL DEFAULT 0
);
CREATE INDEX idx_maintenance_unit ON maintenance_requests (unit_id);

CREATE TABLE documents (
    id           BIGSERIAL PRIMARY KEY,
    entity_type  VARCHAR(50) NOT NULL,
    entity_id    BIGINT NOT NULL,
    file_name    VARCHAR(255) NOT NULL,
    file_path    VARCHAR(500) NOT NULL,
    content_type VARCHAR(100),
    uploaded_by  BIGINT,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by   BIGINT,
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by   BIGINT,
    status       VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version      BIGINT      NOT NULL DEFAULT 0
);
CREATE INDEX idx_documents_entity ON documents (entity_type, entity_id);
