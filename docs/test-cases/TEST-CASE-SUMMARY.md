# Test Case Generation — Cross-Repo Summary

This document is the orchestrator-level rollup of the parallel test-case generation effort across three repositories. Four child Devin sessions were spawned in parallel, each scoped to a defined functional area. Every child produced both BDD Gherkin scenarios and a traditional tabular table, plus a coverage matrix, traceability table, and adapted QA Review Checklist (per `docs/QA_STRATEGY.md` §1.5). All output files live under `docs/test-cases/` in their respective repository.

## At-a-glance totals

| Metric | Value |
|---|---:|
| Repositories covered | 3 |
| Output markdown files | 6 |
| Total test cases | **308** |
| Pull requests opened | 5 (4 child PRs + this summary PR) |
| Known defects flagged with explicit test cases | 3 (BUG-001 / BUG-002 / BUG-003) |

## Test cases per repository and functional area

| Repository | Functional area | File | TCs |
|---|---|---|---:|
| `bnob-git/kemper-insurance-demo` | FR-001 Authentication | `docs/test-cases/FR-001-Authentication-test-cases.md` | 21 |
| `bnob-git/kemper-insurance-demo` | FR-002 Policy Management | `docs/test-cases/FR-002-PolicyManagement-test-cases.md` | 52 |
| `bnob-git/kemper-insurance-demo` | FR-003 Claim Submission | `docs/test-cases/FR-003-ClaimSubmission-test-cases.md` | 50 |
| `bnob-git/kemper-insurance-demo` | FR-004 Dashboard | `docs/test-cases/FR-004-Dashboard-test-cases.md` | 24 |
| `bnob-git/kemper-claims-processing-demo` | PNC claims lifecycle (FNOL, triage, reserve, settlement) | `docs/test-cases/claims-processing-test-cases.md` | 46 |
| `bnob-git/ctm-comparison-site` | Quote, pricing, ranking, error handling, feature flags | `docs/test-cases/ctm-comparison-test-cases.md` | 115 |
| **Total** | | | **308** |

### Repository sub-totals

| Repository | Files | Test cases |
|---|---:|---:|
| `bnob-git/kemper-insurance-demo` | 4 | 147 |
| `bnob-git/kemper-claims-processing-demo` | 1 | 46 |
| `bnob-git/ctm-comparison-site` | 1 | 115 |

## Coverage matrix (scenario type per functional area)

| Functional area | Positive | Negative | Boundary | Exception | Security | Total |
|---|---:|---:|---:|---:|---:|---:|
| FR-001 Authentication | 5 | 5 | 4 | 1 | 6 | 21 |
| FR-002 Policy Management | 11 | 17 | 19 | 2 | 3 | 52 |
| FR-003 Claim Submission | 7 | 11 | 27 | 2 | 3 | 50 |
| FR-004 Dashboard | 10 | 2 | 8 | 2 | 2 | 24 |
| PNC FNOL | 3 | 6 | 4 | 1 | 1 | 15 |
| PNC Triage / Auto-Assignment | 3 | 3 | 2 | 1 | 1 | 10 |
| PNC Reserve Decision | 3 | 3 | 2 | 1 | 1 | 10 |
| PNC Settlement / Closure | 4 | 3 | 2 | 1 | 1 | 11 |
| CTM Quote endpoint | 2 | 5 | 16 | 2 | 2 | 27 |
| CTM Pricing engine | 2 | 2 | 37 | 1 | 1 | 43 |
| CTM Ranking & scoring | 6 | 3 | 5 | 1 | 1 | 16 |
| CTM Error handling | 2 | 5 | 2 | 1 | 3 | 13 |
| CTM Feature flags & admin | 8 | 2 | 2 | 1 | 3 | 16 |
| **Totals** | **66** | **67** | **130** | **17** | **28** | **308** |

Boundary tests dominate by design — every threshold listed in the orchestrator scope (lockout 4 vs 5, session 59 vs 60 min, recent claims 5 vs 6, effective date −30/+90, description size 0/1999/2000/2001, file 25 MB / total 100 MB ± 1 byte, 10th vs 11th open claim, severity 6 vs 7, and every age/mileage/car-value bracket) is covered with values immediately above AND below the threshold.

## Known defects covered

All three seeded bugs in `kemper-claims-processing-demo` have explicit `@bug`-tagged test cases that document **expected** behavior (per spec) AND **actual** observed behavior (per the bug ticket).

| Defect | Description | Test case ID | Repo | File |
|---|---|---|---|---|
| BUG-001 | FNOL validation bypass when `lossType=OTHER` allows submission with `severity=0` and missing required data. | `TC-FNOL-015` | `kemper-claims-processing-demo` | `docs/test-cases/claims-processing-test-cases.md` |
| BUG-002 | Triage uses `"Theft".equals(claim.getLossType())` while seed data is uppercase `"THEFT"`, so theft claims are routed to `ADJUSTER` instead of `SENIOR_ADJUSTER`. | `TC-TRIAGE-010` | `kemper-claims-processing-demo` | `docs/test-cases/claims-processing-test-cases.md` |
| BUG-003 | Reserve auto-calculation uses `double` arithmetic + `(long)` cast, causing rounding/truncation (e.g. severity 3 → 3449 instead of 3450). | `TC-RESERVE-010` | `kemper-claims-processing-demo` | `docs/test-cases/claims-processing-test-cases.md` |

## Backlog gaps additionally covered (CTM)

The CTM child also surfaced two backlog items that received explicit security/regression coverage:

| Backlog item | Description | Test case IDs |
|---|---|---|
| BACKLOG #16 | Admin / feature-flag endpoint missing authorization. | `TC-FLAG-014`, `TC-FLAG-015` |
| BACKLOG #19 | Postcode input lacks XSS sanitization. | `TC-QUOTE-026` |

## Pull requests

The generated test-case files live in the four child PRs below. This summary file is added in a fifth PR.

| # | Repository | PR | Branch |
|---|---|---|---|
| 1 | `bnob-git/kemper-insurance-demo` | [PR #8 — FR-001 Auth + FR-004 Dashboard](https://github.com/bnob-git/kemper-insurance-demo/pull/8) | `devin/1777910882-test-cases-fr001-fr004` |
| 2 | `bnob-git/kemper-insurance-demo` | [PR #9 — FR-002 Policy + FR-003 Claim](https://github.com/bnob-git/kemper-insurance-demo/pull/9) | `devin/1777910851-test-cases-fr002-fr003` |
| 3 | `bnob-git/kemper-claims-processing-demo` | [PR #26 — PNC claims lifecycle (BUG-001/002/003)](https://github.com/bnob-git/kemper-claims-processing-demo/pull/26) | `devin/1777910876-claims-processing-test-cases` |
| 4 | `bnob-git/ctm-comparison-site` | [PR #6 — CTM pricing/ranking/errors/flags](https://github.com/bnob-git/ctm-comparison-site/pull/6) | `devin/1777910862-ctm-test-cases` |

## File links (after each child PR is merged)

Once the corresponding child PR is merged, these in-repo links become live:

### `bnob-git/kemper-insurance-demo`
- [`docs/test-cases/FR-001-Authentication-test-cases.md`](https://github.com/bnob-git/kemper-insurance-demo/blob/main/docs/test-cases/FR-001-Authentication-test-cases.md) — TC ID prefix `TC-FR001`
- [`docs/test-cases/FR-002-PolicyManagement-test-cases.md`](https://github.com/bnob-git/kemper-insurance-demo/blob/main/docs/test-cases/FR-002-PolicyManagement-test-cases.md) — TC ID prefix `TC-FR002`
- [`docs/test-cases/FR-003-ClaimSubmission-test-cases.md`](https://github.com/bnob-git/kemper-insurance-demo/blob/main/docs/test-cases/FR-003-ClaimSubmission-test-cases.md) — TC ID prefix `TC-FR003`
- [`docs/test-cases/FR-004-Dashboard-test-cases.md`](https://github.com/bnob-git/kemper-insurance-demo/blob/main/docs/test-cases/FR-004-Dashboard-test-cases.md) — TC ID prefix `TC-FR004`

### `bnob-git/kemper-claims-processing-demo`
- [`docs/test-cases/claims-processing-test-cases.md`](https://github.com/bnob-git/kemper-claims-processing-demo/blob/main/docs/test-cases/claims-processing-test-cases.md) — TC ID prefixes `TC-FNOL`, `TC-TRIAGE`, `TC-RESERVE`, `TC-SETTLE`

### `bnob-git/ctm-comparison-site`
- [`docs/test-cases/ctm-comparison-test-cases.md`](https://github.com/bnob-git/ctm-comparison-site/blob/main/docs/test-cases/ctm-comparison-test-cases.md) — TC ID prefixes `TC-QUOTE`, `TC-PRICING`, `TC-RANK`, `TC-ERR`, `TC-FLAG`

## Quality gates — orchestrator verification

Each child output was checked against the gates in the orchestrator brief; results below.

| Gate | FR-001 | FR-002 | FR-003 | FR-004 | claims-processing | ctm-comparison |
|---|:---:|:---:|:---:|:---:|:---:|:---:|
| BDD Gherkin section present | yes | yes | yes | yes | yes | yes |
| Traditional tabular section present | yes | yes | yes | yes | yes | yes |
| Coverage matrix present | yes | yes | yes | yes | yes | yes |
| Adapted QA Review Checklist present | yes | yes | yes | yes | yes | yes |
| ≥2 positive / ≥2 negative / ≥2 boundary / ≥1 exception / ≥1 security | yes | yes | yes | yes | yes (per area) | yes (per area) |
| Every AC-NNN has ≥1 positive TC | yes | yes | yes | yes | n/a (no AC-NNN) | n/a |
| Every BR-NNN has dedicated coverage | n/a | yes (BR-001..006) | yes (BR-001..005) | yes (BR-001..003) | yes (BR-TRG-*, BR-RES-*) | yes (BR-PRICE-*, BR-RANK-*) |
| Boundary tests on BOTH sides of every threshold | yes | yes | yes | yes | yes | yes |
| Known defects flagged with expected vs actual | n/a | n/a | n/a | n/a | yes (BUG-001/002/003) | n/a (BACKLOG documented) |
| TC IDs follow `TC-{PREFIX}-NNN` zero-padded | yes | yes | yes | yes | yes | yes |
| Tags include scenario-type, suite, feature-area | yes | yes | yes | yes | yes | yes |
| No production code, requirements docs, or `application.yml` modified | yes | yes | yes | yes | yes | yes |

## Functional QA — refinement workflow

Use this prompt template against any of the six files when iterating with QA:

```
Review the generated test cases in <path/to/file>.
1. Identify any gaps in coverage for acceptance criterion <AC-NNN>.
2. Add N additional boundary test cases for <field>.
3. Rewrite TC-XXX-NNN to specify the expected error message content.
4. Convert TC-XXX-NNN..NNN to BDD Gherkin format (or vice versa).
5. Verify all test case IDs follow the TC-XXX-NNN pattern.
6. For known defects, confirm both EXPECTED (per spec) and ACTUAL (per bug ticket) are documented.
```

## Notes on regeneration

- Child sessions are still alive (status = waiting_for_user) and can be reactivated to incorporate QA feedback. Their session URLs are listed in their PR descriptions.
- The orchestrator session's prompt files (`/home/ubuntu/orchestrator/full_child{1..4}.md`) record the exact spec each child worked against — these are the source of truth for any "regenerate this section" requests.
- Repositories without CI configured (`kemper-insurance-demo`, `ctm-comparison-site`) do not run any automated checks against these markdown-only PRs. `kemper-claims-processing-demo` did run CI (2/2 checks passed on PR #26).
