-- =============================================================================
-- Kemper Insurance - Database Schema
-- H2 in-memory database (MySQL-compatible MODE)
--
-- LEGACY: Schema managed manually via schema.sql run at startup.
-- Hibernate hbm2ddl.auto=none — no auto-DDL.
--
-- Migration: Spring Boot 3.x with spring.jpa.hibernate.ddl-auto=validate or
-- use Flyway/Liquibase (spring-boot-starter-data-jpa + flyway-core) for
-- proper versioned migrations. Spring Boot also auto-runs schema.sql and
-- data.sql when spring.sql.init.mode=always, but Flyway/Liquibase is preferred
-- for production.
-- =============================================================================

-- Drop order respects foreign key constraints
DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS claims;
DROP TABLE IF EXISTS policies;
DROP TABLE IF EXISTS users;

-- =============================================================================
-- USERS
-- =============================================================================
CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    email         VARCHAR(150)  NOT NULL,
    password_hash VARCHAR(255)  NOT NULL,
    first_name    VARCHAR(80)   NOT NULL,
    last_name     VARCHAR(80)   NOT NULL,
    agent_code    VARCHAR(20),
    role          VARCHAR(20)   NOT NULL CHECK (role IN ('AGENT', 'CUSTOMER', 'ADMIN')),
    active        BOOLEAN       NOT NULL DEFAULT TRUE,
    last_login    TIMESTAMP,
    created_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_users_email       UNIQUE (email),
    CONSTRAINT uk_users_agent_code  UNIQUE (agent_code)
);

-- =============================================================================
-- POLICIES
-- =============================================================================
CREATE TABLE policies (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    policy_number     VARCHAR(20)       NOT NULL,
    policy_holder_id  BIGINT            NOT NULL,
    coverage_type     VARCHAR(20)       NOT NULL CHECK (coverage_type IN ('AUTO', 'HOME', 'LIFE', 'COMMERCIAL')),
    effective_date    DATE              NOT NULL,
    expiration_date   DATE              NOT NULL,
    premium           DECIMAL(10, 2)    NOT NULL,
    deductible        DECIMAL(10, 2)    NOT NULL,
    status            VARCHAR(20)       NOT NULL CHECK (status IN ('ACTIVE', 'PENDING', 'CANCELLED', 'EXPIRED')),
    coverage_amount   DECIMAL(12, 2),
    notes             VARCHAR(1000),
    created_at        TIMESTAMP         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP         NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_policies_number    UNIQUE (policy_number),
    CONSTRAINT fk_policy_holder      FOREIGN KEY (policy_holder_id) REFERENCES users(id)
);

CREATE INDEX idx_policies_holder     ON policies (policy_holder_id);
CREATE INDEX idx_policies_status     ON policies (status);
CREATE INDEX idx_policies_expiration ON policies (expiration_date);

-- =============================================================================
-- CLAIMS
-- =============================================================================
CREATE TABLE claims (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    claim_number     VARCHAR(20)    NOT NULL,
    policy_id        BIGINT         NOT NULL,
    claimant_name    VARCHAR(150)   NOT NULL,
    date_of_loss     DATE           NOT NULL,
    reported_date    DATE           NOT NULL,
    description      VARCHAR(2000)  NOT NULL,
    incident_type    VARCHAR(100),
    estimated_amount DECIMAL(12, 2),
    settled_amount   DECIMAL(12, 2),
    status           VARCHAR(20)    NOT NULL CHECK (status IN ('OPEN', 'IN_REVIEW', 'APPROVED', 'DENIED', 'SETTLED')),
    assigned_adjuster VARCHAR(150),
    denial_reason    VARCHAR(500),
    created_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_claims_number  UNIQUE (claim_number),
    CONSTRAINT fk_claim_policy   FOREIGN KEY (policy_id) REFERENCES policies(id)
);

CREATE INDEX idx_claims_policy   ON claims (policy_id);
CREATE INDEX idx_claims_status   ON claims (status);
CREATE INDEX idx_claims_adjuster ON claims (assigned_adjuster);

-- =============================================================================
-- AUDIT LOGS
-- =============================================================================
CREATE TABLE audit_logs (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_type   VARCHAR(50)    NOT NULL,
    entity_id     BIGINT         NOT NULL,
    action        VARCHAR(50)    NOT NULL,
    performed_by  VARCHAR(150)   NOT NULL,
    timestamp     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    details       VARCHAR(4000),
    ip_address    VARCHAR(45)
);

CREATE INDEX idx_audit_entity    ON audit_logs (entity_type, entity_id);
CREATE INDEX idx_audit_performer ON audit_logs (performed_by);
CREATE INDEX idx_audit_timestamp ON audit_logs (timestamp);
