#!/usr/bin/env bash
# End-to-end curl smoke test against a live server instance.
set -uo pipefail
BASE=http://localhost:8091/api

echo "== Login as admin =="
LOGIN=$(curl -s -X POST "$BASE/auth/login" -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@123"}')
echo "$LOGIN"
TOKEN=$(echo "$LOGIN" | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)
AUTH="Authorization: Bearer $TOKEN"

echo
echo "== Create project =="
PROJECT=$(curl -s -X POST "$BASE/projects" -H "Content-Type: application/json" -H "$AUTH" \
  -d '{"name":"Smoke Test Project","location":"Cairo"}')
echo "$PROJECT"
PROJECT_ID=$(echo "$PROJECT" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)

echo
echo "== Create phase =="
PHASE=$(curl -s -X POST "$BASE/phases" -H "Content-Type: application/json" -H "$AUTH" \
  -d "{\"projectId\":$PROJECT_ID,\"name\":\"Phase 1\"}")
echo "$PHASE"
PHASE_ID=$(echo "$PHASE" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)

echo
echo "== Create building =="
BUILDING=$(curl -s -X POST "$BASE/buildings" -H "Content-Type: application/json" -H "$AUTH" \
  -d "{\"phaseId\":$PHASE_ID,\"name\":\"Building A\"}")
echo "$BUILDING"
BUILDING_ID=$(echo "$BUILDING" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)

echo
echo "== Create unit =="
UNIT=$(curl -s -X POST "$BASE/units" -H "Content-Type: application/json" -H "$AUTH" \
  -d "{\"buildingId\":$BUILDING_ID,\"unitNumber\":\"A-101\",\"unitType\":\"APARTMENT\",\"area\":120.5,\"floor\":1,\"price\":500000.00}")
echo "$UNIT"
UNIT_ID=$(echo "$UNIT" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)

echo
echo "== Create two customers =="
CUST1=$(curl -s -X POST "$BASE/customers" -H "Content-Type: application/json" -H "$AUTH" \
  -d '{"customerNumber":"SMOKE-C1","name":"Customer One","email":"c1@example.com","phone":"0100000001"}')
echo "$CUST1"
CUST1_ID=$(echo "$CUST1" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)

CUST2=$(curl -s -X POST "$BASE/customers" -H "Content-Type: application/json" -H "$AUTH" \
  -d '{"customerNumber":"SMOKE-C2","name":"Customer Two","email":"c2@example.com","phone":"0100000002"}')
echo "$CUST2"
CUST2_ID=$(echo "$CUST2" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)

echo
echo "== Customer 1 reserves the unit (should succeed) =="
RES1=$(curl -s -w "\nHTTP_STATUS:%{http_code}" -X POST "$BASE/reservations" -H "Content-Type: application/json" -H "$AUTH" \
  -d "{\"customerId\":$CUST1_ID,\"unitId\":$UNIT_ID,\"reservationAmount\":10000.00}")
echo "$RES1"
RES1_ID=$(echo "$RES1" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)

echo
echo "== Customer 2 concurrently attempts to reserve the SAME unit (should be REJECTED - 409) =="
RES2=$(curl -s -w "\nHTTP_STATUS:%{http_code}" -X POST "$BASE/reservations" -H "Content-Type: application/json" -H "$AUTH" \
  -d "{\"customerId\":$CUST2_ID,\"unitId\":$UNIT_ID,\"reservationAmount\":10000.00}")
echo "$RES2"

echo
echo "== Sign contract on reservation 1 (total 100000.00, down 10000.00, 3 installments -> non-even split) =="
CONTRACT=$(curl -s -X POST "$BASE/contracts" -H "Content-Type: application/json" -H "$AUTH" \
  -d "{\"contractNumber\":\"SMOKE-CTR-1\",\"reservationId\":$RES1_ID,\"contractDate\":\"2026-01-01\",\"totalAmount\":100000.00,\"downPayment\":10000.00,\"numberOfInstallments\":3,\"firstInstallmentDueDate\":\"2026-02-01\"}")
echo "$CONTRACT"
CONTRACT_ID=$(echo "$CONTRACT" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)

echo
echo "== Verify installment schedule sums exactly to 90000.00 =="
curl -s "$BASE/contracts/$CONTRACT_ID" -H "$AUTH"
echo

INSTALLMENT_ID=$(curl -s "$BASE/contracts/$CONTRACT_ID" -H "$AUTH" | grep -o '"id":[0-9]*' | sed -n '2p' | cut -d: -f2)

echo
echo "== Record a partial payment on the first installment =="
curl -s -X POST "$BASE/payments" -H "Content-Type: application/json" -H "$AUTH" \
  -d "{\"installmentId\":$INSTALLMENT_ID,\"amount\":15000.00,\"paymentMethod\":\"BANK_TRANSFER\",\"referenceNumber\":\"SMOKE-PAY-1\"}"
echo

echo
echo "== Attempt an overpayment on the same installment (should be REJECTED - 409) =="
curl -s -w "\nHTTP_STATUS:%{http_code}\n" -X POST "$BASE/payments" -H "Content-Type: application/json" -H "$AUTH" \
  -d "{\"installmentId\":$INSTALLMENT_ID,\"amount\":50000.00,\"paymentMethod\":\"CASH\",\"referenceNumber\":\"SMOKE-OVERPAY\"}"

echo
echo "== Final installment state (status should be PARTIALLY_PAID) =="
curl -s "$BASE/contracts/$CONTRACT_ID" -H "$AUTH"
echo
echo "== Smoke test complete =="
