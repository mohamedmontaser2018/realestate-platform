"use client";

import { useState } from "react";
import Nav from "@/components/Nav";
import { apiFetch, ApiError } from "@/lib/api";
import { ReservationResponse } from "@/types";

export default function ReservationsPage() {
  const [unitId, setUnitId] = useState("");
  const [reservations, setReservations] = useState<ReservationResponse[]>([]);
  const [error, setError] = useState<string | null>(null);

  async function load(e?: React.FormEvent) {
    e?.preventDefault();
    setError(null);
    try {
      const data = await apiFetch<ReservationResponse[]>(`/reservations?unitId=${unitId}`);
      setReservations(data);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Failed to load reservations");
    }
  }

  async function cancel(id: number) {
    setError(null);
    try {
      await apiFetch(`/reservations/${id}/cancel`, { method: "POST" });
      load();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Failed to cancel reservation");
    }
  }

  return (
    <main>
      <Nav />
      <div className="mx-auto max-w-6xl px-6 py-8">
        <h1 className="mb-6 text-2xl font-semibold">Reservations</h1>

        <form onSubmit={load} className="mb-6 flex items-end gap-3 rounded-lg border bg-white p-4">
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-600">Unit ID</label>
            <input className="rounded border px-3 py-1.5 text-sm" value={unitId} onChange={(e) => setUnitId(e.target.value)} required />
          </div>
          <button type="submit" className="rounded bg-brand-600 px-4 py-1.5 text-sm font-medium text-white hover:bg-brand-700">
            Load
          </button>
        </form>

        {error && <p className="mb-4 text-sm text-red-600">{error}</p>}

        <table className="w-full overflow-hidden rounded-lg border bg-white text-sm">
          <thead className="bg-slate-50 text-left text-slate-500">
            <tr>
              <th className="px-4 py-2">ID</th>
              <th className="px-4 py-2">Customer</th>
              <th className="px-4 py-2">Amount</th>
              <th className="px-4 py-2">Status</th>
              <th className="px-4 py-2"></th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {reservations.map((r) => (
              <tr key={r.id}>
                <td className="px-4 py-2">{r.id}</td>
                <td className="px-4 py-2">{r.customerId}</td>
                <td className="px-4 py-2">{r.reservationAmount}</td>
                <td className="px-4 py-2">{r.status}</td>
                <td className="px-4 py-2">
                  {r.status === "PENDING" && (
                    <button onClick={() => cancel(r.id)} className="rounded bg-red-50 px-3 py-1 text-xs font-medium text-red-600 hover:bg-red-100">
                      Cancel
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </main>
  );
}
