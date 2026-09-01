"use client";

import { useState } from "react";
import Nav from "@/components/Nav";
import { apiFetch, ApiError } from "@/lib/api";
import { UnitResponse } from "@/types";

export default function UnitsPage() {
  const [buildingId, setBuildingId] = useState("");
  const [units, setUnits] = useState<UnitResponse[]>([]);
  const [customerId, setCustomerId] = useState("");
  const [amount, setAmount] = useState("10000.00");
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function loadUnits(e?: React.FormEvent) {
    e?.preventDefault();
    setError(null);
    try {
      const data = await apiFetch<UnitResponse[]>(`/buildings/${buildingId}/units`);
      setUnits(data);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Failed to load units");
    }
  }

  async function reserve(unitId: number) {
    setMessage(null);
    setError(null);
    try {
      await apiFetch("/reservations", {
        method: "POST",
        body: JSON.stringify({ customerId: Number(customerId), unitId, reservationAmount: Number(amount) }),
      });
      setMessage(`Unit ${unitId} reserved successfully.`);
      loadUnits();
    } catch (err) {
      // A 409 here means another concurrent reservation attempt won the race first -
      // exactly the guarded-update behavior this platform is built around.
      setError(err instanceof ApiError ? err.message : "Reservation failed");
    }
  }

  return (
    <main>
      <Nav />
      <div className="mx-auto max-w-6xl px-6 py-8">
        <h1 className="mb-2 text-2xl font-semibold">Units</h1>
        <p className="mb-6 text-sm text-slate-500">
          Reservations use a concurrency-safe guarded update: if two people try to reserve the
          same unit at once, exactly one succeeds and the other gets a clean rejection.
        </p>

        <form onSubmit={loadUnits} className="mb-6 flex flex-wrap items-end gap-3 rounded-lg border bg-white p-4">
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-600">Building ID</label>
            <input className="rounded border px-3 py-1.5 text-sm" value={buildingId} onChange={(e) => setBuildingId(e.target.value)} required />
          </div>
          <button type="submit" className="rounded bg-brand-600 px-4 py-1.5 text-sm font-medium text-white hover:bg-brand-700">
            Load Units
          </button>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-600">Customer ID (to reserve)</label>
            <input className="rounded border px-3 py-1.5 text-sm" value={customerId} onChange={(e) => setCustomerId(e.target.value)} />
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-600">Reservation Amount</label>
            <input className="rounded border px-3 py-1.5 text-sm" value={amount} onChange={(e) => setAmount(e.target.value)} />
          </div>
        </form>

        {message && <p className="mb-4 text-sm text-green-600">{message}</p>}
        {error && <p className="mb-4 text-sm text-red-600">{error}</p>}

        <table className="w-full overflow-hidden rounded-lg border bg-white text-sm">
          <thead className="bg-slate-50 text-left text-slate-500">
            <tr>
              <th className="px-4 py-2">ID</th>
              <th className="px-4 py-2">Unit #</th>
              <th className="px-4 py-2">Type</th>
              <th className="px-4 py-2">Price</th>
              <th className="px-4 py-2">Status</th>
              <th className="px-4 py-2"></th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {units.map((u) => (
              <tr key={u.id}>
                <td className="px-4 py-2">{u.id}</td>
                <td className="px-4 py-2">{u.unitNumber}</td>
                <td className="px-4 py-2">{u.unitType}</td>
                <td className="px-4 py-2">{u.price}</td>
                <td className="px-4 py-2">{u.status}</td>
                <td className="px-4 py-2">
                  {u.status === "AVAILABLE" && (
                    <button
                      onClick={() => reserve(u.id)}
                      className="rounded bg-brand-600 px-3 py-1 text-xs font-medium text-white hover:bg-brand-700"
                    >
                      Reserve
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
