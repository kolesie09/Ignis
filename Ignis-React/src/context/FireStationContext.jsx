import { createContext, useContext, useState, useEffect } from "react";
import { apiFetch } from "../api/api.js";
import { useAuth } from "./AuthContext.jsx";

// 1. Sama "szuflada" — na razie pusta
const FireStationContext = createContext(null);

// 2. Provider — komponent, który trzyma stan i udostępnia go dzieciom
export const FireStationProvider = ({ children }) => {
  const [fireStations, setFireStations] = useState([]);
  const [error, setError] = useState("");
  const { authenticated } = useAuth();
  const [selectedFireStationId, setSelectedFireStationId] = useState(
    () => localStorage.getItem("fireStationId") ?? "",
  );

  // 3. Zmiana jednostki = stan (żeby React przerysował) + localStorage (żeby przetrwało F5)
  const selectFireStation = (id) => {
    const value = String(id);
    setSelectedFireStationId(value);
    localStorage.setItem("fireStationId", value);
  };

  useEffect(() => {
    const loadFireStations = async () => {
      try {
        setError("");

        // apiFetch sam dokleja token JWT do nagłówka Authorization.
        const response = await apiFetch("/api/fire-stations/available");

        // response.ok === true tylko dla statusów 200–299.
        if (!response.ok) {
          throw new Error("Nie udało się pobrać jednostek");
        }

        const data = await response.json();
        setFireStations(data);
        const savedId = localStorage.getItem("fireStationId");
        const savedIsValid = data.some(
          (station) => String(station.id) === savedId,
        );
        if (!savedIsValid && data.length > 0) {
          selectFireStation(data[0].id);
        }
      } catch (error) {
        setError(error.message);
      }
    };

    if (!authenticated) {
      setFireStations([]);
      setSelectedFireStationId("");
      localStorage.removeItem("fireStationId");
      return;
    }
    loadFireStations();
  }, [authenticated]);

  return (
    <FireStationContext.Provider
      value={{ selectedFireStationId, selectFireStation, fireStations, error }}
    >
      {children}
    </FireStationContext.Provider>
  );
};

// 4. Hook — skrót do wyciągania danych z szuflady
export const useFireStation = () => {
  const context = useContext(FireStationContext);

  if (!context) {
    throw new Error(
      "useFireStation musi być użyte wewnątrz FireStationProvider",
    );
  }

  return context;
};
