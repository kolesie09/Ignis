import React from "react";
import SidebarItem from "../components/SidebarItem";
import { useAuth } from "../context/AuthContext.jsx";
// (opcjonalnie ikony)
import {
  Home,
  FileText,
  ShoppingBag,
  Mail,
  ChartNoAxesCombined,
  Archive,
  Settings,
} from "lucide-react";

export default function Sidebar({ open, onOpenChange }) {
  const { roles, hasRole, hasAnyRole } = useAuth();
  // Zamknij ESC
  React.useEffect(() => {
    function onKey(e) {
      if (e.key === "Escape") onOpenChange(false);
    }
    if (open) window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [open, onOpenChange]);

  // Kliknięcie linku zamyka panel (szczególnie przydatne na mobile)
  const closeAnd =
    (fn) =>
    (...args) => {
      if (typeof fn === "function") fn(...args);
      onOpenChange(false);
    };

  return (
    <>
      {/* Overlay (mobile) */}
      <div
        aria-hidden={!open}
        onClick={() => onOpenChange(false)}
        className={`fixed inset-0 bg-black/40 transition-opacity md:hidden ${
          open ? "opacity-100" : "opacity-0 pointer-events-none"
        }`}
      />

      {/* Sidebar */}
      <aside
        id="sidebar"
        aria-label="Sidenav"
        className={`fixed top-0 left-0 z-40 w-64 h-screen  transition-transform duration-300
          ${open ? "translate-x-0" : "-translate-x-full"}
          sm:translate-x-0 md:static `}
      >
        <div className="overflow-y-auto py-5 px-3 h-full  bg-white border-r border-gray-200 dark:bg-gray-800 dark:border-gray-700">
          <h1 className="text-2xl font-bold text-center mb-5 dark:text-gray-100">
            IGNIS
          </h1>
          <ul className="space-y-2">
            <SidebarItem
              label="Dashboard"
              icon={Home}
              to={"/"}
              onNavigate={() => onOpenChange(false)}
            />

            <SidebarItem
              label="Dokumentacja"
              icon={FileText}
              subItems={[
                { label: "Karta wyjazdu", to: "/documents/departurecard" }, // Zmieniono z "/documents/departurecard"
                { label: "Karta szkoleń", to: "#billing" },
                { label: "Karta ćwiczeń", to: "#invoice" },
                { label: "Karta kierowcy", to: "#invoice" },
                { label: "Historia", to: "/documents/history" },
              ]}
              onNavigate={() => onOpenChange(false)}
            />
            <SidebarItem
              label="Statystyki"
              icon={ChartNoAxesCombined}
              subItems={[
                {
                  label: "Strażackie",
                  to: "/statistics/firefighterstatistics",
                }, // Zmieniono z "/statistics/firefighter"
                { label: "Karta szkoleń", to: "#billing" },
                { label: "Karta ćwiczeń", to: "#invoice" },
                { label: "Karta kierowcy", to: "#invoice" },
              ]}
              onNavigate={() => onOpenChange(false)}
            />

            <SidebarItem
              label="Administacja"
              icon={Archive}
              to={"/"} // Zmieniono z "/home" – jeśli ma prowadzić do głównej prywatnej strony
              subItems={[
                ...(hasAnyRole(["ROLE_F"])
                  ? [
                      {
                        label: "Dane osobowe",
                        to: "/administration/myaccount",
                      },
                    ]
                  : []), // Zmieniono z "/administration/myaccount"
                { label: "Składki", to: "administration/membershipfees" },
                { label: "Karta ćwiczeń", to: "#invoice" },
                { label: "Karta kierowcy", to: "#invoice" },
              ]}
              onNavigate={() => onOpenChange(false)}
            />

            <SidebarItem
              label="Pages"
              icon={FileText}
              subItems={["Settings", "Kanban", "Calendar"]}
              onNavigate={() => onOpenChange(false)}
            />

            <SidebarItem
              label="Sales"
              icon={ShoppingBag}
              subItems={[
                { label: "Products", href: "#products" },
                { label: "Billing", href: "#billing" },
                { label: "Invoice", href: "#invoice" },
              ]}
              onNavigate={() => onOpenChange(false)}
            />

            {hasAnyRole(["ROLE_ADMIN", "ROLE_SUPER_ADMIN"]) && (
              <SidebarItem
                label="Ustawienia"
                icon={Settings}
                to="/settings"
                onNavigate={() => onOpenChange(false)}
              />
            )}
          </ul>

          {/* Dolna sekcja */}
          <ul className="pt-5 mt-5 space-y-2 border-t border-gray-200 dark:border-gray-700">
            {["Docs", "Components", "Help"].map((label) => (
              <li key={label}>
                <a
                  href="#"
                  onClick={closeAnd()}
                  className="flex items-center p-2 text-base font-normal text-gray-900 rounded-lg transition duration-75 hover:bg-gray-100 dark:hover:bg-gray-700 dark:text-white group"
                >
                  {/* (ikony zostawiłem jak w Twoim kodzie – skrócone dla czytelności) */}
                  <span className="ml-3">{label}</span>
                </a>
              </li>
            ))}
          </ul>
        </div>
      </aside>
    </>
  );
}
