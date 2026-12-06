import { useState, useEffect } from "react";
import { apiFetch } from "../../api/api";
function DictionarySection({ title, endpoint }) {
  const [items, setItems] = useState([]);
  const [error, setError] = useState("");
  useEffect(() => {
    const loadItems = async () => {
      try {
        const response = await apiFetch(endpoint);
        if (!response.ok) {
          setError("Nie udało sie pobrac danych");
          return;
        }

        const data = await response.json();
        setItems(data);
      } catch (error) {
        console.error("Błąd pobierania dla pojazdu:", error);
        setError("Wystąpił błąd podczas pobierania danych");
      }
    };

    loadItems();
  }, [endpoint]);

  return (
    <>
      <h2 className="mt-6 text-xl font-semibold">{title}</h2>
      {items.length > 0 ? (
        <ul className="mt-2 list-disc pl-6">
          {items.map((item) => (
            <li key={item.id}>{item.name}</li>
          ))}
        </ul>
      ) : (
        <p className="mt-2 text-gray-400">Brak pozycji</p>
      )}
      {error && <p className="mt-2 text-red-400">{error}</p>}
    </>
  );
}

function VehicleDictionaries() {
  return (
    <div className="p-6 text-gray-100">
      <h1 className="text-2xl font-bold">Słowniki pojazdów</h1>

      <DictionarySection title="Statusy" endpoint="/api/vehicles/statuses" />
      <DictionarySection title="Typy" endpoint="/api/vehicles/types" />
    </div>
  );
}

export default VehicleDictionaries;
