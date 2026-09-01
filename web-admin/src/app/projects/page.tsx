"use client";

import { useEffect, useState } from "react";
import Nav from "@/components/Nav";
import { apiFetch, ApiError } from "@/lib/api";
import { ProjectResponse } from "@/types";

export default function ProjectsPage() {
  const [projects, setProjects] = useState<ProjectResponse[]>([]);
  const [name, setName] = useState("");
  const [location, setLocation] = useState("");
  const [error, setError] = useState<string | null>(null);

  function refresh() {
    apiFetch<ProjectResponse[]>("/projects").then(setProjects).catch((e) => setError(e.message));
  }

  useEffect(refresh, []);

  async function createProject(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await apiFetch("/projects", { method: "POST", body: JSON.stringify({ name, location }) });
      setName("");
      setLocation("");
      refresh();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Failed to create project");
    }
  }

  return (
    <main>
      <Nav />
      <div className="mx-auto max-w-6xl px-6 py-8">
        <h1 className="mb-6 text-2xl font-semibold">Projects</h1>

        <form onSubmit={createProject} className="mb-8 flex flex-wrap items-end gap-3 rounded-lg border bg-white p-4">
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-600">Name</label>
            <input className="rounded border px-3 py-1.5 text-sm" value={name} onChange={(e) => setName(e.target.value)} required />
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-600">Location</label>
            <input className="rounded border px-3 py-1.5 text-sm" value={location} onChange={(e) => setLocation(e.target.value)} />
          </div>
          <button type="submit" className="rounded bg-brand-600 px-4 py-1.5 text-sm font-medium text-white hover:bg-brand-700">
            Add Project
          </button>
        </form>

        {error && <p className="mb-4 text-sm text-red-600">{error}</p>}

        <table className="w-full overflow-hidden rounded-lg border bg-white text-sm">
          <thead className="bg-slate-50 text-left text-slate-500">
            <tr>
              <th className="px-4 py-2">ID</th>
              <th className="px-4 py-2">Name</th>
              <th className="px-4 py-2">Location</th>
              <th className="px-4 py-2">Status</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {projects.map((p) => (
              <tr key={p.id}>
                <td className="px-4 py-2">{p.id}</td>
                <td className="px-4 py-2">{p.name}</td>
                <td className="px-4 py-2">{p.location}</td>
                <td className="px-4 py-2">{p.status}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </main>
  );
}
