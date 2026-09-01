"use client";

import { useEffect, useState } from "react";
import Nav from "@/components/Nav";
import { apiFetch } from "@/lib/api";
import { ProjectResponse, ReservationResponse } from "@/types";

export default function DashboardPage() {
  const [projects, setProjects] = useState<ProjectResponse[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    apiFetch<ProjectResponse[]>("/projects")
      .then(setProjects)
      .catch((e) => setError(e.message));
  }, []);

  return (
    <main>
      <Nav />
      <div className="mx-auto max-w-6xl px-6 py-8">
        <h1 className="mb-6 text-2xl font-semibold">Dashboard</h1>
        {error && <p className="mb-4 text-sm text-red-600">{error}</p>}
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <div className="rounded-lg border bg-white p-6 shadow-sm">
            <p className="text-sm text-slate-500">Projects</p>
            <p className="text-3xl font-semibold text-brand-700">{projects.length}</p>
          </div>
        </div>
        <div className="mt-8 rounded-lg border bg-white p-6 shadow-sm">
          <h2 className="mb-4 text-lg font-medium">Recent Projects</h2>
          <ul className="divide-y">
            {projects.map((p) => (
              <li key={p.id} className="py-2 text-sm">
                <span className="font-medium">{p.name}</span>{" "}
                <span className="text-slate-500">- {p.location} ({p.status})</span>
              </li>
            ))}
            {projects.length === 0 && <li className="py-2 text-sm text-slate-400">No projects yet.</li>}
          </ul>
        </div>
      </div>
    </main>
  );
}
