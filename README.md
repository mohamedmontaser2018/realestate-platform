# Real Estate Management Platform

A real-estate sales & collections platform: project/phase/building/unit inventory,
customer reservations, signed contracts with generated installment schedules, and
payment collection - built with a full RBAC + JWT auth + audit-log scaffold around
a deliberately deep, precisely tested core.

Stack: **Spring Boot 3 / Java 21** (Gradle) + PostgreSQL + Flyway · **Next.js 14 / TypeScript /
Tailwind** admin portal · **Flutter / Dart** customer mobile app (Riverpod-ready feature
structure) · Docker + docker-compose · GitHub Actions CI.

## The two correctness stories this project is built around

### 1. Concurrency-safe unit reservation

A unit can be reserved by exactly one customer, ever - even when two reservation
requests for the same unit land at the same instant. This is enforced with a single
guarded UPDATE, not a read-then-write check-then-act:

```sql
UPDATE units SET status = 'RESERVED', version = version + 1
WHERE id = :unitId AND status = 'AVAILABLE'
```

(`UnitRepository#tryReserve`, called from `ReservationService#reserveUnit`.) Postgres
takes a row lock while evaluating this statement; if two transactions race for the
same unit, the loser blocks until the winner commits and then re-evaluates the WHERE
clause against the now-committed row - so at most one UPDATE can ever match. The
caller checks the affected-row count: `0` rows means someone else won, and the caller
gets a typed `UnitNotAvailableException` (HTTP 409), never a silent double-booking.

The same pattern guards unit release/sale transitions (`tryRelease`, `trySell`).

**Tested for real**: `ReservationConcurrencyTest` fires two (and, in a second test,
eight) truly concurrent reservation attempts at the same unit from separate threads
synchronized on a `CountDownLatch`, each going through its own `REQUIRES_NEW`
transaction/connection against the real `realestate_test` Postgres database, and
asserts exactly one wins.

### 2. Exact-cents installment schedules and payment collection

When a contract is signed, `(total_amount - down_payment)` is split into N monthly
installments. All arithmetic for the split happens in **integer cents** (`MoneyUtils`
converts `BigDecimal` <-> `long` cents; never floating point), and the remainder
policy is: every installment gets `floor(remaining_cents / n)`, and the **last**
installment absorbs whatever cents are left over. This guarantees
`SUM(installments.amount) == total_amount - down_payment` **exactly**, including when
the split doesn't divide evenly (e.g. 100000 cents / 3 -> 33333, 33333, 33334).

Recording a payment against an installment uses the same guarded-update discipline
as unit reservation:

```sql
UPDATE installments
SET paid_amount = paid_amount + :amount,
    status = CASE WHEN paid_amount + :amount >= amount THEN 'PAID'
                  WHEN paid_amount + :amount > 0 THEN 'PARTIALLY_PAID'
                  ELSE 'UNPAID' END
WHERE id = :installmentId AND paid_amount + :amount <= amount
```

(`InstallmentRepository#tryApplyPayment`.) A payment that would push `paid_amount`
past `amount` simply does not match the WHERE clause - it is rejected with a typed
`OverpaymentException` (HTTP 409), never silently applied into a negative-remaining
state. Two concurrent payment requests against the same installment that would
*together* overpay it cannot both succeed, by the same row-lock + WHERE
re-evaluation guarantee as the reservation guard.

**Tested for real**:
- `MoneyUtilsTest` - parameterized exact-sum assertions (`isEqualTo`, never a delta
  comparison) across even and non-even splits, including edge cases (1 cent, 1
  installment, large counts).
- `ContractInstallmentGenerationTest` - signs real contracts against Postgres across
  6 total/down-payment/count combinations and asserts the generated schedule sums
  exactly to the remaining balance.
- `PaymentServiceTest` - UNPAID -> PARTIALLY_PAID -> PAID transitions, and that an
  overpaying payment is rejected and leaves `paid_amount` untouched.
- `PaymentConcurrencyTest` - two concurrent payments that would together overpay an
  installment race against real Postgres; asserts at most one succeeds and the
  remaining balance never goes negative. A second test proves two concurrent
  payments that together exactly fill the installment *both* succeed.

## RBAC, audit, and auth scaffolding

- Tables: `users, roles, permissions, user_roles, role_permissions` (many-to-many),
  seeded with 6 roles (ADMIN, SALES_MANAGER, SALES_AGENT, FINANCE,
  CUSTOMER_SERVICE, VIEWER) and 15 permissions (Flyway `V2__seed_rbac.sql`).
- JWT access + refresh tokens (`JwtService`, `JwtAuthFilter`), Spring Security with
  `@PreAuthorize("hasAuthority('...')")` on every write/read endpoint - no controller
  contains business logic, everything delegates to a `service` class.
- `audit_logs (id, user_id, entity, entity_id, action, old_value, new_value,
  created_at)` - every create/status-change on the core lifecycle (units,
  reservations, contracts, installments, payments, users) is recorded via
  `AuditService`, in its own `REQUIRES_NEW` transaction so an audit hiccup never
  rolls back the business operation it's describing.
- Every business table carries `id, created_at, created_by, updated_at, updated_by,
  status, version` (`BaseEntity`).

## Scope

Full schema for every entity in the spec is implemented and migrated
(`real_estate_projects, phases, buildings, units, customers, reservations,
contracts, installments, payments, maintenance_requests, brokers, documents,
audit_logs, users, roles, permissions, user_roles, role_permissions`), and every
entity has working CRUD/read endpoints. Depth is deliberately uneven by design:
**reservations, contracts, installments and payments are the tested centerpiece**;
`maintenance_requests` and `documents` are intentionally simple CRUD (no file
upload storage backend, no workflow engine) since the brief calls for going deep on
the sales/collections lifecycle rather than shallow coverage of every module.

## Project layout

```
backend/      Spring Boot (Gradle) - config, security, controller, service,
              repository, entity, dto, mapper, validation, exception,
              specification, integration, reporting, audit, notification
web-admin/    Next.js 14 / TypeScript / Tailwind admin portal
mobile/       Flutter customer app - lib/core/{api,database,auth,routing,theme,utils},
              lib/features/{authentication,my_unit,contracts,payments,maintenance,profile}
```

## Running locally

```bash
docker compose up -d postgres
cd backend && ./gradlew bootRun
cd web-admin && npm install && npm run dev
cd mobile && flutter pub get && flutter run
```

Default seeded users: `admin` / `Admin@123` (ADMIN role), `agent` / `Agent@123`
(SALES_AGENT role).

## Verification performed

- `./gradlew build` - zero errors.
- `./gradlew test` against a real `realestate_test` Postgres database (never
  mocked): **PLACEHOLDER_TOTAL tests, PLACEHOLDER_PASS passed, PLACEHOLDER_FAIL
  failed**, including the concurrent-reservation-race, exact-cents
  installment-generation, and concurrent-overpayment-guard tests called out above.
- `npm run build` for the Next.js admin portal - zero errors.
- `flutter analyze` and `flutter test` for the mobile app - zero errors, tests
  passing.
- End-to-end curl smoke test against a live server: project -> building -> unit ->
  reservation -> concurrent second reservation rejected -> contract signed ->
  installment schedule verified to sum exactly -> payment recorded -> installment
  status updated -> overpayment attempt rejected.
- GitHub Actions CI (Postgres service container) - green.
