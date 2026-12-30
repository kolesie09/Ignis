import { useParams } from "react-router-dom";
import { useEffect, useState, useCallback } from "react";
import FireTruckIcon from "@material-symbols/svg-400/outlined/fire_truck-fill.svg?react";
import PersonShieldIcon from "@material-symbols/svg-400/outlined/person_shield-fill.svg?react";
import PersonIcon from "@material-symbols/svg-400/outlined/person-fill.svg?react";
const API_URL = import.meta.env.VITE_API_URL;
import { useAutoReloadOnNewVersion } from "../../hooks/useAutoReloadOnNewVersion";

export default function DepartureBoard() {
  const { token } = useParams();
  useAutoReloadOnNewVersion();
  const [board, setBoard] = useState(null);
  const [error, setError] = useState("");

  const fetchBoard = useCallback(async () => {
    try {
      const response = await fetch(`${API_URL}/api/public/board/${token}`);

      if (!response.ok) {
        setError(await response.text());
        return;
      }

      setBoard(await response.json());
      setError("");
    } catch (error) {
      console.error("Brak połączenia z serwerem: ", error);
      setError("Brak połączenia z serwerem.");
    }
  }, [token]);

  useEffect(() => {
    fetchBoard();
    const intervalId = setInterval(fetchBoard, 5000);

    return () => clearInterval(intervalId);
  }, [fetchBoard]);

  useEffect(() => {
    document.documentElement.classList.add("bg-zinc-950");
    return () => {
      document.documentElement.classList.remove("bg-zinc-950");
    };
  }, []);

  const responders = board?.responders ?? [];
  const driverCount = responders.filter((r) => r.driver).length;
  const commanderCount = responders.filter((r) => r.commander).length;

  return (
    <div className="min-h-screen bg-zinc-950 p-4 text-zinc-100 md:p-8">
      <h1 className="mb-2 text-xl font-bold">
        {board?.fireStationName ?? "Tablica zgłoszeń"}
      </h1>

      {error && (
        <div className="mb-2 rounded-lg border border-red-700 bg-red-900/30 p-2 text-xl text-red-300">
          {error}
        </div>
      )}

      <div className="mb-2 grid grid-cols-3 gap-3 md:gap-1">
        <CountTile label="Jedzie" value={responders.length} />
        <CountTile label="Kierowcy" value={driverCount} warnIfZero />
        <CountTile label="Dowódcy" value={commanderCount} warnIfZero />
      </div>

      {responders.length === 0 ? (
        <p className="text-center text-2xl text-zinc-500">
          Nikt jeszcze się nie zgłosił
        </p>
      ) : (
        <ul className="grid gap-3 grid-cols-[repeat(auto-fill,minmax(18rem,1fr))] ">
          {responders.map((r) => (
            <li
              key={`${r.firefighterName}-${r.respondedAt}`}
              className="flex items-center gap-2 rounded-xl border border-zinc-800 bg-zinc-900 px-3 py-3 text-xl"
            >
              <span className="flex-1 font-semibold">{r.firefighterName}</span>
              <div className="flex flex-col gap-2">
                {r.commander && (
                  <RoleBadge
                    icon={PersonShieldIcon}
                    label="Dowódca"
                    className="bg-red-600 text-white"
                  />
                )}
                {r.driver && (
                  <RoleBadge
                    icon={FireTruckIcon}
                    label="Kierowca"
                    className="bg-green-600 text-white"
                  />
                )}
                {!r.commander && !r.driver && (
                  <RoleBadge
                    icon={PersonIcon}
                    label="Ratownik"
                    className="bg-blue-600 text-white"
                  />
                )}
              </div>
              <span className="text-zinc-400 text-lg">
                {r.respondedAt.slice(11, 16)}
              </span>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

function CountTile({ label, value, warnIfZero }) {
  const color = warnIfZero && value === 0 ? "text-red-500" : "text-green-400";

  return (
    <div className="rounded-2xl border border-zinc-800 bg-zinc-900 p-3 text-center md:p-2">
      <p className="text-sm uppercase text-zinc-400 md:text-md md:tracking-wide">
        {label}
      </p>
      <p className={`text-5xl font-bold md:text-3xl ${color}`}>{value}</p>
    </div>
  );
}

function RoleBadge({ icon: Icon, label, className }) {
  return (
    <span
      title={label}
      aria-label={label}
      className={`flex items-center rounded-lg p-1.5 ${className}`}
    >
      <Icon className="h-4 w-4 fill-current" />
    </span>
  );
}
