import { Link } from "react-router-dom";
import {
  BookA,
  Building2,
  ChevronRight,
  Truck,
  User,
  UserPlus,
} from "lucide-react";
import { useAuth } from "../../context/AuthContext";

const settingsItems = [
  {
    title: "Strażacy",
    description: "Lista strażaków jednostki i ich uprawnienia",
    icon: User,
    to: "/settings/firefighters",
  },
  {
    title: "Dane jednostki",
    description: "Podstawowe informacje o jednostce OSP.",
    icon: Building2,
    to: "/settings/fire-stations",
  },
  {
    title: "Zaproszenia",
    description: "Generowanie zaproszenia dla nowych członków OSP",
    icon: UserPlus,
    to: "/settings/invitation",
  },
  {
    title: "Statusy i typy pojazdów wspólne dla wszystkich jednostek",
    description: "Zarządzanie pojazdami w garażu",
    icon: BookA,
    to: "/settings/vehicle-dictionaries",
    superAdminOnly: true,
  },
  /*{
    title: "Garaż",
    description: "Zarządzanie pojazdami w garażu",
    icon: Truck,
    to: "/settings/vehicle-dictionaries",
  },*/
];

function SettingsCard({ title, description, icon: Icon, to }) {
  return (
    <Link
      to={to}
      className="
        group flex items-center gap-4 rounded-xl
        border border-slate-200 bg-white p-5
        shadow-sm transition
        hover:-translate-y-0.5 hover:border-red-300 hover:shadow-md
      "
    >
      <div
        className="
          flex h-12 w-12 shrink-0 items-center justify-center
          rounded-lg bg-red-50 text-red-600
        "
      >
        <Icon size={24} />
      </div>

      <div className="min-w-0 flex-1">
        <h2 className="font-semibold text-slate-900">{title}</h2>

        <p className="mt-1 text-sm text-slate-500">{description}</p>
      </div>

      <ChevronRight
        size={20}
        className="text-slate-400 transition group-hover:translate-x-1 group-hover:text-red-600"
      />
    </Link>
  );
}

export default function Settings() {
  const { hasRole } = useAuth();
  const isSuperAdmin = hasRole("ROLE_SUPER_ADMIN");
  return (
    <main className="mx-auto w-full max-w-5xl p-4 md:p-8">
      <header className="mb-8">
        <h1 className="text-3xl font-bold text-slate-900">Ustawienia</h1>

        <p className="mt-2 text-slate-500">
          Zarządzaj użytkownikami, rolami i podstawowymi danymi aplikacji.
        </p>
      </header>

      <div className="grid gap-4 md:grid-cols-2">
        {settingsItems
          .filter((item) => !item.superAdminOnly || isSuperAdmin)
          .map((item) => (
            <SettingsCard
              key={item.to}
              title={item.title}
              description={item.description}
              icon={item.icon}
              to={item.to}
            />
          ))}
      </div>
    </main>
  );
}
