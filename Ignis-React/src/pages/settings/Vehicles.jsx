import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { ArrowLeft, Pencil } from "lucide-react";
import { apiFetch } from "../../api/api";
import { Button } from "@headlessui/react";

function Vehicles() {
  const [items, setItems] = useState([]);
  const [error, setError] = useState("");

  const [isAddModalOpen, setIsAddModalOpen] = useState(false);
  const [statuses, setStatuses] = useState([]);
  const [vehicleTypes, setVehicleTypes] = useState([]);
  const [licenceCategories, setLicenceCategories] = useState([]);
  const [fetchError, setFetchError] = useState("");

  const fetchItems = async (endpoint) => {
    try {
      const response = await apiFetch(endpoint);
      if (!response.ok) {
        setFetchError("Nie udało sie pobrać danych");
        return [];
      }

      const data = await response.json();
      return data;
    } catch (error) {
      console.error("Błąd pobierania danych", error);
      setFetchError("Wystąpił błąd podczas pobierania danych");
      return [];
    }
  };

  const openAddModal = async () => {
    setFetchError("");
    const statusesData = await fetchItems("/api/vehicles/statuses");
    const vehicleTypesData = await fetchItems("/api/vehicles/types");
    const licenceCategoryData = await fetchItems("/api/driving-licence-types");
    setStatuses(statusesData);
    setVehicleTypes(vehicleTypesData);
    setLicenceCategories(licenceCategoryData);
    setIsAddModalOpen(true);
  };

  useEffect(() => {
    const loadItems = async () => {
      try {
        const response = await apiFetch(`/api/vehicles`);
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
  }, []);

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
        <h1 className="text-2xl font-bold">Garaż</h1>
        {error && <p className="mt-2 text-red-400">{error}</p>}
        <div className="mt-4 overflow-x-auto rounded-lg border border-gray-700 bg-gray-800 shadow">
          <table className="w-full border-collapse">
            <thead>
              <tr className="bg-gray-700 text-left text-gray-100">
                <th className="p-3">Numery operacyjne</th>
                <th className="p-3">Oznaczenie</th>
                <th className="p-3">Miejsca</th>
                <th className="p-3">Kategoria prawa jazdy</th>
                <th className="p-3">Status</th>
                <th className="p-3"> </th>
              </tr>
            </thead>

            <tbody>
              {items.length > 0 ? (
                <>
                  {items.map((item) => (
                    <tr
                      key={item.id}
                      className="border-t border-gray-700 hover:bg-gray-700"
                    >
                      <td className="p-3">{item.title}</td>
                      <td className="p-3">{item.carMarkings}</td>
                      <td className="p-3">{item.firefightersCount}</td>
                      <td className="p-3">{item.drivingLicenceCategory}</td>
                      <td className="p-3">{item.statusName}</td>

                      <td className="p-3">
                        <Link to={`/settings/vehicles/${item.id}`}>
                          <Pencil
                            size={18}
                            className="text-gray-400 hover:text-gray-900"
                          />
                        </Link>
                      </td>
                    </tr>
                  ))}
                </>
              ) : (
                <tr>
                  <td colSpan={6} className="p-3 text-gray-400 ">
                    Brak pojazdów
                  </td>
                </tr>
              )}
            </tbody>
          </table>

          <Button
            className="w-full rounded bg-gray-600 px-4 py-2 hover:bg-gray-500"
            onClick={openAddModal}
          >
            Dodaj pojazd
          </Button>
        </div>
        {isAddModalOpen && (
          <div className="fixed inset-0 flex items-center justify-center bg-black/60">
            <div className="w-full max-w-md rounded-lg bg-gray-800 p-6 shadow-lg">
              <h2 className="text-xl font-bold">Nowy pojazd</h2>
              {fetchError && <p className="mt-2 text-red-400">{fetchError}</p>}

              <pre className="mt-2 text-xs">
                {JSON.stringify(
                  { statuses, vehicleTypes, licenceCategories },
                  null,
                  2,
                )}
              </pre>
              <div className="mt-6 flex justify-end gap-2">
                <button
                  onClick={() => setIsAddModalOpen(false)}
                  className="rounded bg-gray-600 px-4 py-2 hover:bg-gray-500"
                >
                  Zamknij
                </button>
              </div>
            </div>
          </div>
        )}
      </div>
    </main>
  );
}

export default Vehicles;
