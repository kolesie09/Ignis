import { useState, useEffect } from "react";
import { apiFetch } from "../../api/api";

function VehicleDictionaries() {
  const [statuses, setStatuses] = useState([]);
  const [types, setTypes] = useState([]);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchStatusesVehicle = async () => {
      try {
        const response = await apiFetch(`/api/vehicles/statuses`);
        if (!response.ok) {
          setError("Nie udało sie pobrac danych");
          return;
        }

        const data = await response.json();
        setStatuses(data);
      } catch (error) {
        console.error("Błąd pobierania statusu dla pojazdu:", error);
        setError("Wystąpił błąd podczas pobierania danych");
      }
    };

    const fetchTypesVehicle = async () => {
      try {
        const response = await apiFetch(`/api/vehicles/types`);
        if (!response.ok) {
          setError("Nie udało sie pobrać danych");
          return;
        }

        const data = await response.json();
        setTypes(data);
      } catch (error) {
        console.error("Błąd podczas pobierania typów dla pojazdów:", error);
        setError("Wystąpił błąd podczas pobierania danych");
      }
    };

    fetchStatusesVehicle();
    fetchTypesVehicle();
  }, []);
  return (
    <div className="p-6 text-gray-100">
      <h1 className="text-2xl font-bold">Słowniki pojazdów</h1>
      {error && <p className="mt-2 text-red-400">{error}</p>}

      <h2 className="mt-6 text-xl font-semibold">Statusy</h2>
      {statuses.length > 0 ? (
        <ul className="mt-2 list-disc pl-6">
          {statuses.map((status) => (
            <li key={status.id}>{status.name}</li>
          ))}
        </ul>
      ) : (
        <p className="mt-2 text-gray-400">Brak pozycji</p>
      )}

      <h2 className="mt-6 text-xl font-semibold">Typy</h2>

      {types.length > 0 ? (
        <ul className="mt-2 list-disc pl-6">
          {types.map((type) => (
            <li key={type.id}>{type.name}</li>
          ))}
        </ul>
      ) : (
        <p className="mt-2 text-gray-400">Brak pozycji</p>
      )}
    </div>
  );
}

export default VehicleDictionaries;
