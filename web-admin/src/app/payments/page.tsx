"use client";

import { useState } from "react";
import Nav from "@/components/Nav";
import { apiFetch, ApiError } from "@/lib/api";
import { PaymentResponse } from "@/types";

export default function PaymentsPage() {
  const [installmentId, setInstallmentId] = useState("");
  const [amount, setAmount] = useState("");
  const [method, setMethod] = useState("BANK_TRANSFER");
  const [reference, setReference] = useState("");
  const [payments, setPayments] = useState<PaymentResponse[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  async function loadPayments(id: string) {
    try {
      const data = await apiFetch<PaymentResponse[]>(`/payments?installmentId=${id}`);
      setPayments(data);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Failed to load payments");
    }
  }

  async function recordPayment(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setMessage(null);
    try {
      await apiFetch("/payments", {
        method: "POST",
        body: JSON.stringify({
          installmentId: Number(installmentId),
          amount: Number(amount),
          paymentMethod: method,
          referenceNumber: reference,
        }),
      });
      setMessage("Payment recorded.");
      loadPayments(installmentId);
    } catch (err) {
      // A 409 here means this payment would overpay the installment - rejected,
      // not silently applied (same guarded-update discipline as reservations).
      setError(err instanceof ApiError ? err.message : "Failed to record payment");
    }
  }

  return (
    <main>
      <Nav />
      <div className="mx-auto max-w-6xl px-6 py-8">
        <h1 className="mb-2 text-2xl font-semibold">Payments</h1>
        <p className="mb-6 text-sm text-slate-500">
          A payment that would overpay an installment beyond its amount is rejected outright.
        </p>

        <form onSubmit={recordPayment} className="mb-8 grid grid-cols-2 gap-3 rounded-lg border bg-white p-4 sm:grid-cols-4">
          <input placeholder="Installment ID" className="rounded border px-3 py-1.5 text-sm" value={installmentId} onChange={(e) => setInstallmentId(e.target.value)} required />
          <input placeholder="Amount" className="rounded border px-3 py-1.5 text-sm" value={amount} onChange={(e) => setAmount(e.target.value)} required />
          <select className="rounded border px-3 py-1.5 text-sm" value={method} onChange={(e) => setMethod(e.target.value)}>
            <option value="BANK_TRANSFER">Bank Transfer</option>
            <option value="CASH">Cash</option>
            <option value="CHECK">Check</option>
            <option value="CARD">Card</option>
          </select>
          <input placeholder="Reference #" className="rounded border px-3 py-1.5 text-sm" value={reference} onChange={(e) => setReference(e.target.value)} />
          <button type="submit" className="rounded bg-brand-600 px-4 py-1.5 text-sm font-medium text-white hover:bg-brand-700">
            Record Payment
          </button>
          <button type="button" onClick={() => loadPayments(installmentId)} className="rounded bg-slate-100 px-4 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-200">
            View Payments
          </button>
        </form>

        {message && <p className="mb-4 text-sm text-green-600">{message}</p>}
        {error && <p className="mb-4 text-sm text-red-600">{error}</p>}

        <table className="w-full overflow-hidden rounded-lg border bg-white text-sm">
          <thead className="bg-slate-50 text-left text-slate-500">
            <tr>
              <th className="px-4 py-2">ID</th>
              <th className="px-4 py-2">Date</th>
              <th className="px-4 py-2">Amount</th>
              <th className="px-4 py-2">Method</th>
              <th className="px-4 py-2">Reference</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {payments.map((p) => (
              <tr key={p.id}>
                <td className="px-4 py-2">{p.id}</td>
                <td className="px-4 py-2">{p.paymentDate}</td>
                <td className="px-4 py-2">{p.amount}</td>
                <td className="px-4 py-2">{p.paymentMethod}</td>
                <td className="px-4 py-2">{p.referenceNumber}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </main>
  );
}
