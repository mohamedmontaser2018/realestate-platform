"use client";

import { useEffect, useState } from "react";
import Nav from "@/components/Nav";
import { apiFetch, ApiError } from "@/lib/api";

interface UserResponse {
  id: number;
  username: string;
  email: string;
  fullName: string;
  enabled: boolean;
  roleNames: string[];
}

const ROLES = ["ADMIN", "SALES_MANAGER", "SALES_AGENT", "FINANCE", "CUSTOMER_SERVICE", "VIEWER"];

export default function UsersPage() {
  const [users, setUsers] = useState<UserResponse[]>([]);
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [fullName, setFullName] = useState("");
  const [role, setRole] = useState("SALES_AGENT");
  const [error, setError] = useState<string | null>(null);

  function refresh() {
    apiFetch<UserResponse[]>("/users").then(setUsers).catch((e) => setError(e.message));
  }

  useEffect(refresh, []);

  async function createUser(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await apiFetch("/users", {
        method: "POST",
        body: JSON.stringify({ username, email, password, fullName, roleNames: [role] }),
      });
      setUsername("");
      setEmail("");
      setPassword("");
      setFullName("");
      refresh();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Failed to create user");
    }
  }

  return (
    <main>
      <Nav />
      <div className="mx-auto max-w-6xl px-6 py-8">
        <h1 className="mb-6 text-2xl font-semibold">Users &amp; Roles</h1>

        <form onSubmit={createUser} className="mb-8 grid grid-cols-2 gap-3 rounded-lg border bg-white p-4 sm:grid-cols-5">
          <input placeholder="Username" className="rounded border px-3 py-1.5 text-sm" value={username} onChange={(e) => setUsername(e.target.value)} required />
          <input placeholder="Email" className="rounded border px-3 py-1.5 text-sm" value={email} onChange={(e) => setEmail(e.target.value)} required />
          <input placeholder="Full Name" className="rounded border px-3 py-1.5 text-sm" value={fullName} onChange={(e) => setFullName(e.target.value)} required />
          <input placeholder="Password" type="password" className="rounded border px-3 py-1.5 text-sm" value={password} onChange={(e) => setPassword(e.target.value)} required />
          <select className="rounded border px-3 py-1.5 text-sm" value={role} onChange={(e) => setRole(e.target.value)}>
            {ROLES.map((r) => (
              <option key={r} value={r}>{r}</option>
            ))}
          </select>
          <button type="submit" className="col-span-2 rounded bg-brand-600 px-4 py-1.5 text-sm font-medium text-white hover:bg-brand-700 sm:col-span-1">
            Create User
          </button>
        </form>

        {error && <p className="mb-4 text-sm text-red-600">{error}</p>}

        <table className="w-full overflow-hidden rounded-lg border bg-white text-sm">
          <thead className="bg-slate-50 text-left text-slate-500">
            <tr>
              <th className="px-4 py-2">ID</th>
              <th className="px-4 py-2">Username</th>
              <th className="px-4 py-2">Email</th>
              <th className="px-4 py-2">Roles</th>
              <th className="px-4 py-2">Enabled</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {users.map((u) => (
              <tr key={u.id}>
                <td className="px-4 py-2">{u.id}</td>
                <td className="px-4 py-2">{u.username}</td>
                <td className="px-4 py-2">{u.email}</td>
                <td className="px-4 py-2">{u.roleNames.join(", ")}</td>
                <td className="px-4 py-2">{u.enabled ? "Yes" : "No"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </main>
  );
}
