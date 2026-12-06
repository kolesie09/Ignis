import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { apiFetch } from "../../api/api";
import { Input } from "@headlessui/react";
import { ArrowLeft } from "lucide-react";
function DictionarySection({ title, endpoint }) {
  const [items, setItems] = useState([]);
  const [error, setError] = useState("");
  const [newName, setNewName] = useState("");

  const handleAdd = async () => {
    setError("");

    try {
      const response = await apiFetch(endpoint, {
        method: "POST",
        body: JSON.stringify({ name: newName }),
      });

      if (!response.ok) {
        setError(await response.text());
        return;
      }

      const listResponse = await apiFetch(endpoint);
      if (!listResponse.ok) {
        setError(await listResponse.text());
        return;
      }
      const data = await listResponse.json();
      setNewName("");
      setItems(data);
    } catch (error) {
      console.error("Błąd pobierania danych dla pojazdu:", error);
      setError("Wystąpił błąd podczas pobierania danych");
    }
  };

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
        console.error("Błąd pobierania danych dla pojazdu:", error);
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
      <div className="mt-2 flex gap-2">
        <Input
          type="text"
          maxLength={50}
          className="border rounded-lg w-full flex gap-2"
          value={newName}
          onChange={(e) => setNewName(e.target.value)}
        />
        <button
          className="rounded bg-gray-600 px-4 py-2 hover:bg-gray-500"
          onClick={handleAdd}
        >
          Dodaj
        </button>
      </div>
      {error && <p className="mt-2 text-red-400">{error}</p>}
    </>
  );
}

function VehicleDictionaries() {
  return (
    <main className="mx-auto w-full max-w-6xl p-4 md:p-8">
      <Link
        to="/settings"
        className="
          mb-6 inline-flex items-center gap-2
          text-sm text-slate-500
          transition hover:text-red-600
        "
      >
        <ArrowLeft size={18} />
        Wróć do ustawień
      </Link>
      <div className="p-6 text-gray-100">
        <div className="mt-4 max-w-xl rounded-lg border border-gray-700 bg-gray-800 p-6 shadow">
          <h1 className="text-2xl font-bold">Słowniki pojazdów</h1>

          <DictionarySection
            title="Statusy"
            endpoint="/api/vehicles/statuses"
          />
          <DictionarySection title="Typy" endpoint="/api/vehicles/types" />
        </div>
      </div>
    </main>
  );
}

export default VehicleDictionaries;
