"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { clearTokens } from "@/lib/api";

const LINKS = [
  { href: "/dashboard", label: "Dashboard" },
  { href: "/projects", label: "Projects" },
  { href: "/units", label: "Units" },
  { href: "/reservations", label: "Reservations" },
  { href: "/contracts", label: "Contracts" },
  { href: "/payments", label: "Payments" },
  { href: "/users", label: "Users" },
];

export default function Nav() {
  const pathname = usePathname();
  const router = useRouter();

  return (
    <nav className="border-b bg-white">
      <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
        <span className="text-lg font-semibold text-brand-700">Real Estate Platform</span>
        <div className="flex items-center gap-4 text-sm">
          {LINKS.map((link) => (
            <Link
              key={link.href}
              href={link.href}
              className={
                pathname === link.href
                  ? "font-semibold text-brand-600"
                  : "text-slate-600 hover:text-brand-600"
              }
            >
              {link.label}
            </Link>
          ))}
          <button
            onClick={() => {
              clearTokens();
              router.replace("/login");
            }}
            className="rounded bg-slate-100 px-3 py-1 text-slate-700 hover:bg-slate-200"
          >
            Logout
          </button>
        </div>
      </div>
    </nav>
  );
}
