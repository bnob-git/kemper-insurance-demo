# FR-002: Policy Management

| Field          | Value                              |
|----------------|------------------------------------|
| **Requirement ID** | FR-002                         |
| **Title**      | Insurance Policy Management         |
| **Module**     | Policy Administration               |
| **Priority**   | High                                |
| **Status**     | Approved                            |
| **Version**    | 3.0                                 |
| **Author**     | Kemper Insurance Business Analyst Team |
| **Last Updated** | 2024-01-15                        |

---

## Description

The Kemper Insurance portal must enable agents and customers to view, search, filter, create, edit, and manage insurance policies. The system supports multiple insurance product lines including Auto, Home, Life, and Commercial coverage. Agents have full CRUD capabilities, while customers have read-only access to their own policies.

---

## Coverage Types Supported

| Coverage Type | Sub-Types                                                     |
|---------------|---------------------------------------------------------------|
| Auto          | Liability, Collision, Comprehensive, Uninsured Motorist, PIP |
| Home          | Dwelling, Personal Property, Liability, ALE, Medical Payments |
| Life          | Term Life, Whole Life, Universal Life                         |
| Commercial    | General Liability, Property, Workers Comp, Business Auto      |

---

## Acceptance Criteria

1. **AC-001** — The policy list page shall display all policies accessible to the logged-in user. Agents see all policies they manage; customers see only their own policies.

2. **AC-002** — Agents shall be able to filter the policy list by coverage type (Auto, Home, Life, Commercial). The filter shall be applied without a full page reload and shall update the result count label.

3. **AC-003** — Agents shall be able to filter the policy list by policy status (Active, Pending, Cancelled, Expired). Multiple status filters may be active simultaneously.

4. **AC-004** — The policy search bar shall allow searching by policy number. The search shall be triggered by pressing Enter or clicking the Search button. An empty search shall reload the unfiltered list.

5. **AC-005** — Agents shall be able to create a new Auto insurance policy by providing: policyholder name, date of birth, VIN, vehicle make/model/year, effective date, coverage limit, and deductible. The system shall assign a unique policy number upon save.

6. **AC-006** — Agents shall be able to create a new Home insurance policy by providing: policyholder name, property address, property type, year built, square footage, effective date, coverage limit, and deductible.

7. **AC-007** — Agents shall be able to edit the following fields on an existing policy: policyholder contact information, coverage limit, deductible amount, and insured property/vehicle details. Policy number, effective date, and coverage type cannot be modified after initial creation.

8. **AC-008** — Agents shall be able to cancel a policy by selecting a cancellation reason from a predefined list. Upon cancellation, the policy status must change to "Cancelled" and the cancellation date must be recorded.

9. **AC-009** — The policy detail page shall include a Claims tab that displays all insurance claims linked to that policy, showing claim number, type, date submitted, and current status.

10. **AC-010** — When no policies match the current search or filter criteria, the system shall display: *"No policies found matching your search criteria."*

---

## Business Rules

- **BR-001**: Policy effective date must not be more than 30 days in the past or more than 90 days in the future at time of creation.
- **BR-002**: Policy expiration date must be after the effective date. Standard policy terms are 6 months or 12 months.
- **BR-003**: Cancellation reasons must be selected from the approved list: Customer Request, Non-Payment, Underwriting Decision, Fraud Investigation, Duplicate Policy, Vehicle/Property Sold.
- **BR-004**: A policy cannot be created for a vehicle with a VIN that is already associated with an active policy in the system.
- **BR-005**: Coverage limits must be within the underwriting guidelines per product type (e.g., Auto max: $500,000; Home max: $2,000,000).
- **BR-006**: Annual premium is calculated by the rating engine and is read-only in the portal — agents cannot manually override the premium.

---

## Non-Functional Requirements

- **NFR-001 Performance**: The policy list page shall load within 3 seconds for up to 1,000 policies.
- **NFR-002 Pagination**: The policy list shall support pagination with configurable page sizes of 10, 25, 50, and 100 records.
- **NFR-003 Export**: The policy list shall support export to CSV format for the current filtered result set.
- **NFR-004 Audit Trail**: All policy create, edit, and cancellation events shall be captured in the audit log with user ID, timestamp, and changed field values.

---

## Test Coverage

| Test ID                    | Test Type   | Covered AC        |
|----------------------------|-------------|-------------------|
| PolicyRegressionTest       | Regression  | AC-001 through AC-010 |
| policy_management.feature  | BDD         | AC-001 through AC-010 |
| policy_detail.feature      | BDD         | AC-007, AC-009    |
| PolicyClaimIntegrationTest | Integration | AC-009            |
