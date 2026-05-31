"use client";
import { useState } from "react";
import Link from "next/link";
import { useRouter, usePathname } from "next/navigation";
import { clearSession, getStoredUser } from "@/lib/auth";

export default function Navbar() {
  const router = useRouter();
  const path = usePathname();
  const user = getStoredUser();
  const [menuOpen, setMenuOpen] = useState(false);

  function logout() {
    clearSession();
    router.push("/auth/login");
  }

  return (
    <nav className="bg-white border-b border-gray-100 sticky top-0 z-10">
      <div className="max-w-5xl mx-auto px-4 sm:px-6">

        {/* Main row */}
        <div className="flex items-center justify-between h-14">
          <Link href="/dashboard" className="flex items-center gap-1">
            <span className="text-xl font-bold text-indigo-600">Ghost</span>
            <span className="text-xl font-bold text-gray-800">Coach</span>
          </Link>

          {/* Desktop nav */}
          <div className="hidden sm:flex items-center gap-6 text-sm font-medium text-gray-600">
            <Link
              href="/dashboard"
              className={path === "/dashboard" ? "text-indigo-600" : "hover:text-indigo-600 transition-colors"}
            >
              Analyse
            </Link>
            <Link
              href="/history"
              className={path === "/history" ? "text-indigo-600" : "hover:text-indigo-600 transition-colors"}
            >
              History
            </Link>
            <div className="flex items-center gap-3 pl-4 border-l border-gray-200">
              <span className="text-gray-500">{user?.fullName}</span>
              <button onClick={logout} className="text-red-500 hover:text-red-700 transition-colors">
                Sign out
              </button>
            </div>
          </div>

          {/* Mobile hamburger */}
          <button
            className="sm:hidden p-2 text-gray-600 hover:text-indigo-600 transition-colors"
            onClick={() => setMenuOpen((v) => !v)}
            aria-label="Toggle menu"
          >
            {menuOpen ? (
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
              </svg>
            ) : (
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 12h16M4 18h16" />
              </svg>
            )}
          </button>
        </div>

        {/* Mobile menu */}
        {menuOpen && (
          <div className="sm:hidden border-t border-gray-100 py-4 flex flex-col gap-4 text-sm font-medium text-gray-600">
            <Link
              href="/dashboard"
              onClick={() => setMenuOpen(false)}
              className={path === "/dashboard" ? "text-indigo-600" : "hover:text-indigo-600 transition-colors"}
            >
              Analyse
            </Link>
            <Link
              href="/history"
              onClick={() => setMenuOpen(false)}
              className={path === "/history" ? "text-indigo-600" : "hover:text-indigo-600 transition-colors"}
            >
              History
            </Link>
            <div className="flex items-center justify-between pt-3 border-t border-gray-100">
              <span className="text-gray-500 text-xs">{user?.fullName}</span>
              <button
                onClick={logout}
                className="text-red-500 hover:text-red-700 transition-colors"
              >
                Sign out
              </button>
            </div>
          </div>
        )}

      </div>
    </nav>
  );
}
