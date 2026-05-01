-- =============================================================================
-- Kemper Insurance - Seed Data
-- Realistic demo data for development and testing
--
-- Passwords (BCrypt encoded, strength 10):
--   admin@kemper.com     → Admin1234!
--   j.martinez@kemper.com → Agent1234!
--   sarah.johnson@email.com → Customer1234!
--
-- LEGACY: Static SQL seed file loaded at startup via H2 INIT parameter.
-- Migration: Spring Boot runs data.sql automatically when
-- spring.sql.init.mode=always (dev) or use Flyway versioned migrations (prod).
-- =============================================================================

-- =============================================================================
-- USERS (3 users: 1 admin, 1 agent, 1 customer)
-- =============================================================================

INSERT INTO users (id, email, password_hash, first_name, last_name, agent_code, role, active, last_login, created_at, updated_at)
VALUES
-- Admin: admin@kemper.com / Admin1234!
(1, 'admin@kemper.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
 'Robert', 'Kemper', NULL, 'ADMIN', TRUE,
 '2024-01-15 09:00:00', '2023-06-01 08:00:00', '2024-01-15 09:00:00'),

-- Agent: j.martinez@kemper.com / Agent1234!
(2, 'j.martinez@kemper.com',
 '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQkLulM7a0z2c4/KFMzwEF5wW9NXAK',
 'Jose', 'Martinez', 'AG-1042', 'AGENT', TRUE,
 '2024-01-14 14:30:00', '2023-06-01 08:00:00', '2024-01-14 14:30:00'),

-- Customer: sarah.johnson@email.com / Customer1234!
(3, 'sarah.johnson@email.com',
 '$2a$10$GRLdNijSQMUvl/au9ofL.eDwmoohbQkuVDKkqA1NRKG3OFiIXqA1.',
 'Sarah', 'Johnson', NULL, 'CUSTOMER', TRUE,
 '2024-01-13 11:45:00', '2023-09-15 10:00:00', '2024-01-13 11:45:00');

-- =============================================================================
-- POLICIES (8 policies across coverage types)
-- =============================================================================

INSERT INTO policies (id, policy_number, policy_holder_id, coverage_type, effective_date, expiration_date,
                      premium, deductible, status, coverage_amount, notes, created_at, updated_at)
VALUES
-- Sarah's auto policy (active)
(1, 'KP-000001', 3, 'AUTO', '2023-07-01', '2024-07-01',
 142.50, 500.00, 'ACTIVE', 100000.00,
 '2015 Toyota Camry - VIN 4T1BF1FK9FU123456', '2023-06-28 09:00:00', '2023-07-01 10:00:00'),

-- Sarah's home policy (active)
(2, 'KP-000002', 3, 'HOME', '2023-09-01', '2024-09-01',
 215.00, 1500.00, 'ACTIVE', 450000.00,
 '742 Evergreen Terrace, Springfield, IL 62701', '2023-08-25 14:00:00', '2023-09-01 09:00:00'),

-- Sarah's life policy (active)
(3, 'KP-000003', 3, 'LIFE', '2022-01-15', '2032-01-15',
 88.75, 0.00, 'ACTIVE', 500000.00,
 'Term life - 10 year. Beneficiary: David Johnson', '2022-01-10 11:00:00', '2022-01-15 09:00:00'),

-- Agent-held commercial policy for a small business (active)
(4, 'KP-000004', 2, 'COMMERCIAL', '2023-03-01', '2024-03-01',
 875.00, 5000.00, 'ACTIVE', 2000000.00,
 'Martinez Family Bakery LLC - General Liability + Property', '2023-02-20 10:00:00', '2023-03-01 08:00:00'),

-- Expired auto policy (Sarah - previous term)
(5, 'KP-000005', 3, 'AUTO', '2022-07-01', '2023-07-01',
 135.00, 500.00, 'EXPIRED', 100000.00,
 '2015 Toyota Camry - prior term policy', '2022-06-25 09:00:00', '2023-07-02 00:01:00'),

-- Pending new home policy
(6, 'KP-000006', 3, 'HOME', '2024-03-01', '2025-03-01',
 198.50, 1000.00, 'PENDING', 380000.00,
 'Pending underwriting review - rental property', '2024-01-10 15:00:00', '2024-01-10 15:00:00'),

-- Active commercial - agent personal
(7, 'KP-000007', 2, 'COMMERCIAL', '2023-08-15', '2024-08-15',
 1200.00, 10000.00, 'ACTIVE', 5000000.00,
 'Commercial auto fleet - 12 vehicles. Acct #COMM-0042', '2023-08-01 10:00:00', '2023-08-15 09:00:00'),

-- Cancelled policy (admin account - test data)
(8, 'KP-000008', 1, 'AUTO', '2023-01-01', '2024-01-01',
 110.00, 250.00, 'CANCELLED', 50000.00,
 'Test policy - cancelled during QA', '2023-01-02 09:00:00', '2023-04-01 14:00:00');

-- =============================================================================
-- CLAIMS (5 claims)
-- =============================================================================

INSERT INTO claims (id, claim_number, policy_id, claimant_name, date_of_loss, reported_date,
                    description, incident_type, estimated_amount, settled_amount, status,
                    assigned_adjuster, denial_reason, created_at, updated_at)
VALUES
-- CL-000001: Settled rear-end collision on Sarah's auto policy
(1, 'CL-000001', 1, 'Sarah Johnson',
 '2023-09-14', '2023-09-15',
 'Rear-end collision at intersection of Oak St and 5th Ave. Claimant vehicle was stopped at red light when struck by uninsured motorist. Damage to rear bumper, trunk lid, and taillights.',
 'Collision - Rear End',
 4800.00, 4250.00, 'SETTLED',
 'Mike Chen', NULL,
 '2023-09-15 10:30:00', '2023-10-20 16:00:00'),

-- CL-000002: Open claim - storm damage to home
(2, 'CL-000002', 2, 'Sarah Johnson',
 '2024-01-08', '2024-01-09',
 'Severe windstorm caused significant damage to the roof (approximately 30% of shingles displaced), a broken picture window in the living room, and a fallen tree on the back fence. Emergency tarping completed by contractor.',
 'Wind / Storm Damage',
 18500.00, NULL, 'IN_REVIEW',
 'Patricia Williams', NULL,
 '2024-01-09 08:45:00', '2024-01-12 11:00:00'),

-- CL-000003: Approved fender-bender
(3, 'CL-000003', 1, 'Sarah Johnson',
 '2023-11-22', '2023-11-22',
 'Minor collision in grocery store parking lot. Claimant backed into a parked vehicle. Other driver agreed at scene. Police report filed. Damage: rear quarter panel and bumper.',
 'Collision - Parking Lot',
 2100.00, NULL, 'APPROVED',
 'Mike Chen', NULL,
 '2023-11-22 18:00:00', '2023-12-01 10:00:00'),

-- CL-000004: Denied claim (damage predates policy)
(4, 'CL-000004', 4, 'Jose Martinez',
 '2023-05-12', '2023-06-10',
 'Water damage to commercial kitchen equipment (walk-in freezer compressor failure). Equipment shows signs of pre-existing corrosion dating back more than 12 months prior to policy inception.',
 'Equipment Breakdown',
 22000.00, NULL, 'DENIED',
 'Patricia Williams',
 'Claim denied: damage investigation determined the compressor failure originated from pre-existing corrosion predating policy inception date (2023-03-01). Per policy exclusion clause 4.2(b), pre-existing conditions are excluded from coverage.',
 '2023-06-10 09:00:00', '2023-07-03 14:30:00'),

-- CL-000005: Open new theft claim on commercial policy
(5, 'CL-000005', 7, 'Jose Martinez',
 '2024-01-11', '2024-01-12',
 'Overnight theft of construction equipment from commercial yard. Stolen items include 2x industrial generators (model Generac GP8000E), hydraulic jack set, and assorted power tools. Police report #24-00823 filed with Springfield PD.',
 'Theft',
 31500.00, NULL, 'OPEN',
 NULL, NULL,
 '2024-01-12 07:30:00', '2024-01-12 07:30:00');

-- =============================================================================
-- AUDIT LOGS
-- =============================================================================

INSERT INTO audit_logs (id, entity_type, entity_id, action, performed_by, timestamp, details, ip_address)
VALUES
-- User login events
(1, 'User', 1, 'LOGIN', 'admin@kemper.com', '2024-01-15 09:00:00', 'Successful login', '10.0.0.1'),
(2, 'User', 2, 'LOGIN', 'j.martinez@kemper.com', '2024-01-14 14:30:00', 'Successful login', '10.0.0.5'),
(3, 'User', 3, 'LOGIN', 'sarah.johnson@email.com', '2024-01-13 11:45:00', 'Successful login', '192.168.1.101'),

-- Policy creation events
(4, 'Policy', 1, 'CREATE', 'j.martinez@kemper.com', '2023-06-28 09:00:00', 'Policy created: KP-000001', '10.0.0.5'),
(5, 'Policy', 2, 'CREATE', 'j.martinez@kemper.com', '2023-08-25 14:00:00', 'Policy created: KP-000002', '10.0.0.5'),
(6, 'Policy', 3, 'CREATE', 'j.martinez@kemper.com', '2022-01-10 11:00:00', 'Policy created: KP-000003', '10.0.0.5'),
(7, 'Policy', 4, 'CREATE', 'j.martinez@kemper.com', '2023-02-20 10:00:00', 'Policy created: KP-000004', '10.0.0.5'),
(8, 'Policy', 8, 'STATUS_CHANGE', 'admin@kemper.com', '2023-04-01 14:00:00', 'Status changed: ACTIVE -> CANCELLED', '10.0.0.1'),
(9, 'Policy', 5, 'STATUS_CHANGE', 'system', '2023-07-02 00:01:00', 'Status changed: ACTIVE -> EXPIRED (scheduled expiration)', NULL),

-- Claim events
(10, 'Claim', 1, 'CREATE', 'sarah.johnson@email.com', '2023-09-15 10:30:00', 'Claim created: CL-000001 for policy: KP-000001', '192.168.1.101'),
(11, 'Claim', 1, 'STATUS_CHANGE', 'j.martinez@kemper.com', '2023-09-16 09:00:00', 'Status changed: OPEN -> IN_REVIEW', '10.0.0.5'),
(12, 'Claim', 1, 'STATUS_CHANGE', 'j.martinez@kemper.com', '2023-09-28 14:00:00', 'Status changed: IN_REVIEW -> APPROVED', '10.0.0.5'),
(13, 'Claim', 1, 'STATUS_CHANGE', 'j.martinez@kemper.com', '2023-10-20 16:00:00', 'Status changed: APPROVED -> SETTLED | Settlement: $4,250.00', '10.0.0.5'),
(14, 'Claim', 2, 'CREATE', 'sarah.johnson@email.com', '2024-01-09 08:45:00', 'Claim created: CL-000002 for policy: KP-000002', '192.168.1.101'),
(15, 'Claim', 2, 'STATUS_CHANGE', 'admin@kemper.com', '2024-01-12 11:00:00', 'Status changed: OPEN -> IN_REVIEW | Adjuster assigned: Patricia Williams', '10.0.0.1'),
(16, 'Claim', 3, 'CREATE', 'sarah.johnson@email.com', '2023-11-22 18:00:00', 'Claim created: CL-000003 for policy: KP-000001', '192.168.1.101'),
(17, 'Claim', 3, 'STATUS_CHANGE', 'j.martinez@kemper.com', '2023-12-01 10:00:00', 'Status changed: OPEN -> IN_REVIEW', '10.0.0.5'),
(18, 'Claim', 3, 'STATUS_CHANGE', 'j.martinez@kemper.com', '2023-12-08 14:30:00', 'Status changed: IN_REVIEW -> APPROVED', '10.0.0.5'),
(19, 'Claim', 4, 'CREATE', 'j.martinez@kemper.com', '2023-06-10 09:00:00', 'Claim created: CL-000004 for policy: KP-000004', '10.0.0.5'),
(20, 'Claim', 4, 'STATUS_CHANGE', 'admin@kemper.com', '2023-07-03 14:30:00', 'Status changed: IN_REVIEW -> DENIED | Reason: Pre-existing condition exclusion', '10.0.0.1'),
(21, 'Claim', 5, 'CREATE', 'j.martinez@kemper.com', '2024-01-12 07:30:00', 'Claim created: CL-000005 for policy: KP-000007', '10.0.0.5'),

-- User management
(22, 'User', 3, 'CREATE', 'admin@kemper.com', '2023-09-15 10:00:00', 'User created: sarah.johnson@email.com role=CUSTOMER', '10.0.0.1'),
(23, 'User', 2, 'UPDATE', 'admin@kemper.com', '2023-10-01 11:00:00', 'User updated: j.martinez@kemper.com (agent code assigned)', '10.0.0.1');
