"use client";

import { useState } from "react";
import Nav from "@/components/Nav";
import { apiFetch, ApiError } from "@/lib/api";
import { ContractResponse } from "@/types";

export default function ContractsPage() {
  const [reservationId, setReservationId] = useState("");
  const [contractNumber, setContractNumber] = useState("");
  const [contractDate, setContractDate] = useState("");
  const [totalAmount, setTotalAmount] = useState("");
  const [downPayment, setDownPayment] = useState("0");
  const [numberOfInstallments, setNumberOfInstallments] = useState("12");
  const [firstDueDate, setFirstDueDate] = useState("");
  const [contract, setContract] = useState<ContractResponse | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function signContract(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      const result = await apiFetch<ContractResponse>("/contracts", {
        method: "POST",
        body: JSON.stringify({
          contractNumber,
          reservationId: Number(reservationId),
          contractDate,
          totalAmount: Number(totalAmount),
          downPayment: Number(downPayment),
          numberOfInstallments: Number(numberOfInstallments),
          firstInstallmentDueDate: firstDueDate,
        }),
      });
      setContract(result);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Failed to sign contract");
    }
  }

  async function loadContract(id: string) {
    setError(null);
    try {
      const result = await apiFetch<ContractResponse>(`/contracts/${id}`);
      setContract(result);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Failed to load contract");
    }
  }

  const sum = contract?.installments.reduce((acc, i) => acc + i.amount, 0) ?? 0;

  return (
    <main>
      <Nav />
      <div className="mx-auto max-w-6xl px-6 py-8">
        <h1 className="mb-2 text-2xl font-semibold">Contracts</h1>
        <p className="mb-6 text-sm text-slate-500">
          Signing a contract splits (total - down payment) into exact-cents installments; the last
          installment absorbs any remainder so the schedule always sums back exactly.
        </p>

        <form onSubmit={signContract} className="mb-8 grid grid-cols-2 gap-3 rounded-lg border bg-white p-4 sm:grid-cols-4">
          <input placeholder="Reservation ID" className="rounded border px-3 py-1.5 text-sm" value={reservationId} onChange={(e) => setReservationId(e.target.value)} required />
          <input placeholder="Contract Number" className="rounded border px-3 py-1.5 text-sm" value={contractNumber} onChange={(e) => setContractNumber(e.target.value)} required />
          <input type="date" placeholder="Contract Date" className="rounded border px-3 py-1.5 text-sm" value={contractDate} onChange={(e) => setContractDate(e.target.value)} required />
          <input placeholder="Total Amount" className="rounded border px-3 py-1.5 text-sm" value={totalAmount} onChange={(e) => setTotalAmount(e.target.value)} required />
          <input placeholder="Down Payment" className="rounded border px-3 py-1.5 text-sm" value={downPayment} onChange={(e) => setDownPayment(e.target.value)} />
          <input placeholder="# Installments" className="rounded border px-3 py-1.5 text-sm" value={numberOfInstallments} onChange={(e) => setNumberOfInstallments(e.target.value)} />
          <input type="date" placeholder="First Due Date" className="rounded border px-3 py-1.5 text-sm" value={firstDueDate} onChange={(e) => setFirstDueDate(e.target.value)} required />
          <button type="submit" className="rounded bg-brand-600 px-4 py-1.5 text-sm font-medium text-white hover:bg-brand-700">
            Sign Contract
          </button>
        </form>

        <div className="mb-4 flex items-end gap-3">
          <input placeholder="Load contract by ID" className="rounded border px-3 py-1.5 text-sm" onKeyDown={(e) => {
            if (e.key === "Enter") loadContract((e.target as HTMLInputElement).value);
          }} />
        </div>

        {error && <p className="mb-4 text-sm text-red-600">{error}</p>}

        {contract && (
          <div className="rounded-lg border bg-white p-4">
            <h2 className="mb-2 font-medium">{contract.contractNumber} - {contract.status}</h2>
            <p className="mb-4 text-sm text-slate-500">
              Total {contract.totalAmount} - Down {contract.downPayment} = Remaining {sum.toFixed(2)}
            </p>
            <table className="w-full text-sm">
              <thead className="bg-slate-50 text-left text-slate-500">
                <tr>
                  <th className="px-3 py-2">#</th>
                  <th className="px-3 py-2">Due</th>
                  <th className="px-3 py-2">Amount</th>
                  <th className="px-3 py-2">Paid</th>
                  <th className="px-3 py-2">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y">
                {contract.installments.map((i) => (
                  <tr key={i.id}>
                    <td className="px-3 py-2">{i.installmentNumber}</td>
                    <td className="px-3 py-2">{i.dueDate}</td>
                    <td className="px-3 py-2">{i.amount}</td>
                    <td className="px-3 py-2">{i.paidAmount}</td>
                    <td className="px-3 py-2">{i.status}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </main>
  );
}
