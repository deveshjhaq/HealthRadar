import React from "react";
import { Link, Outlet, useLocation } from "react-router-dom";

const navItems = [
  { path: "/admin", label: "Dashboard Overview" },
  { path: "/admin/users", label: "User Management" },
  { path: "/admin/providers/pending", label: "Provider Verification" },
  { path: "/admin/hospitals", label: "Hospitals" },
  { path: "/admin/finance/refunds", label: "Financials" },
  { path: "/admin/content", label: "Content Management" },
  { path: "/admin/settings", label: "Settings & Logs" },
];

export default function AdminLayout() {
  const location = useLocation();
  return (
    <div className="min-h-screen flex bg-gray-50">
      <aside className="w-64 bg-gray-900 text-white flex flex-col">
        <div className="px-4 py-4 text-xl font-semibold">HealthRadar Admin</div>
        <nav className="flex-1 space-y-1 px-2">
          {navItems.map((item) => {
            const active = location.pathname === item.path;
            return (
              <Link
                key={item.path}
                to={item.path}
                className={`block px-3 py-2 rounded-md text-sm ${
                  active ? "bg-gray-800" : "hover:bg-gray-800"
                }`}
              >
                {item.label}
              </Link>
            );
          })}
        </nav>
      </aside>
      <main className="flex-1 p-6">
        <Outlet />
      </main>
    </div>
  );
}
