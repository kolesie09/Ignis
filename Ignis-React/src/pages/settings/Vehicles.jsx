import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { ArrowLeft, Pencil } from "lucide-react";
import { apiFetch } from "../../api/api";
import { Button } from "@headlessui/react";
const emptyForm = {
  carOperationalNumber: "",
  places: "",
  statusVehicleId: "",
  typeOfDrivingLicenceId: "",
  carMarkings: "",
  carBrand: "",
  carModel: "",
  typeVehicleId: "",
  dateCarProduction: "",
  dateCarPurchase: "",
};

function Vehicles() {
  const [items, setItems] = useState([]);
  const [error, setError] = useState("");

  const [isAddModalOpen, setIsAddModalOpen] = useState(false);
  const [statuses, setStatuses] = useState([]);
  const [vehicleTypes, setVehicleTypes] = useState([]);
  const [licenceCategories, setLicenceCategories] = useState([]);
  const [fetchError, setFetchError] = useState("");
  const inputClass =
    "w-full rounded-lg border mt-2 mb-2 bg-gray-700 px-2 py-1 text-gray-100 focus:bg-white focus:text-gray-900";

  const [form, setForm] = useState(emptyForm);
  const [formError, setFormError] = useState("");

  const [editingId, setEditingId] = useState(null);

  const handleAdd = async () => {
    setFormError("");

    const payload = {
      ...form,
      places: form.places === "" ? null : Number(form.places),
      carMarkings: form.carMarkings || null,
      carBrand: form.carBrand || null,
      carModel: form.carModel || null,
      typeVehicleId: form.typeVehicleId || null,
      dateCarProduction: form.dateCarProduction || null,
      dateCarPurchase: form.dateCarPurchase || null,
    };
    try {
      const url = editingId ? `/api/vehicles/${editingId}` : "/api/vehicles";
      const method = editingId ? "PUT" : "POST";

      const response = await apiFetch(url, {
        method,
        body: JSON.stringify(payload),
      });
      if (!response.ok) {
        setFormError(await response.text());
        return;
      }
      setForm(emptyForm);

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

      setIsAddModalOpen(false);
    } catch (error) {
      console.error("Nie udało sie zapisać danych w bazie danych:", error);
      setFormError("Wystąpił błąd podczas zapisu");
    }
  };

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
  const loadDictionaries = async () => {
    const statusesData = await fetchItems("/api/vehicles/statuses");
    const vehicleTypesData = await fetchItems("/api/vehicles/types");
    const licenceCategoryData = await fetchItems("/api/driving-licence-types");
    setStatuses(statusesData);
    setVehicleTypes(vehicleTypesData);
    setLicenceCategories(licenceCategoryData);
  };

  const openAddModal = async () => {
    setForm(emptyForm);
    setFetchError("");
    setEditingId(null);
    await loadDictionaries();
    setIsAddModalOpen(true);
  };

  const openEditModal = async (id) => {
    setError("");
    setFormError("");

    await loadDictionaries();
    try {
      const response = await apiFetch(`/api/vehicles/${id}`);
      if (!response.ok) {
        setError(await response.text());
        return;
      }

      const data = await response.json();

      setForm({
        ...data,
        carMarkings: data.carMarkings ?? "",
        carBrand: data.carBrand ?? "",
        carModel: data.carModel ?? "",
        typeVehicleId: data.typeVehicleId ?? "",
        dateCarProduction: data.dateCarProduction ?? "",
        dateCarPurchase: data.dateCarPurchase ?? "",
      });

      setEditingId(id);
      setIsAddModalOpen(true);
    } catch (error) {
      console.error("Błąd pobierania danych:", error);
      setError("Wystąpił błąd połączenia");
    }
  };

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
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
                        <Button onClick={() => openEditModal(item.id)}>
                          <Pencil
                            size={18}
                            className="text-gray-400 hover:text-gray-900"
                          />
                        </Button>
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
            <div className="w-full max-w-md rounded-lg bg-gray-800 p-6 shadow-lg max-h-[90vh] overflow-y-auto">
              <h2 className="text-xl font-bold mb-2">
                {editingId ? "Edycja pojazdu" : "Nowy pojazd"}
              </h2>
              {fetchError && <p className="mt-2 text-red-400">{fetchError}</p>}

              <p>
                Numer operacyjny <span className="text-red-400">*</span>
              </p>
              <input
                name="carOperationalNumber"
                value={form.carOperationalNumber}
                type="text"
                onChange={handleChange}
                maxLength={20}
                className={inputClass}
              />

              <p>
                Liczba miejsc <span className="text-red-400">*</span>
              </p>
              <input
                name="places"
                value={form.places}
                onChange={handleChange}
                type="number"
                min={1}
                max={20}
                className={inputClass}
              />

              <p>
                Status pojazdu <span className="text-red-400">*</span>
              </p>
              <select
                name="statusVehicleId"
                value={form.statusVehicleId}
                onChange={handleChange}
                className={inputClass}
              >
                <option value="">— wybierz —</option>
                {statuses.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name}
                  </option>
                ))}
              </select>

              <p>
                Prawo jazdy <span className="text-red-400">*</span>
              </p>
              <select
                name="typeOfDrivingLicenceId"
                value={form.typeOfDrivingLicenceId}
                onChange={handleChange}
                className={inputClass}
              >
                <option value="">— wybierz —</option>
                {licenceCategories.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name}
                  </option>
                ))}
              </select>

              <p>Oznaczenia</p>
              <input
                name="carMarkings"
                value={form.carMarkings}
                onChange={handleChange}
                maxLength={50}
                className={inputClass}
              />

              <p>Producent</p>
              <input
                name="carBrand"
                value={form.carBrand}
                onChange={handleChange}
                maxLength={50}
                className={inputClass}
              />

              <p>Model</p>
              <input
                name="carModel"
                value={form.carModel}
                onChange={handleChange}
                maxLength={50}
                className={inputClass}
              />

              <p>Typ pojazdu</p>
              <select
                name="typeVehicleId"
                value={form.typeVehicleId}
                onChange={handleChange}
                className={inputClass}
              >
                <option value="">— wybierz —</option>
                {vehicleTypes.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name}
                  </option>
                ))}
              </select>

              <p>Data produkcji</p>
              <input
                name="dateCarProduction"
                type="date"
                value={form.dateCarProduction}
                onChange={handleChange}
                className={inputClass}
              />

              <p>Data pozyskania</p>
              <input
                name="dateCarPurchase"
                type="date"
                value={form.dateCarPurchase}
                onChange={handleChange}
                className={inputClass}
              />
              <p>
                Pola oznaczone <span className="text-red-400">*</span> są
                obowiązkowe
              </p>
              {formError && <p className="mt-2 text-red-400">{formError}</p>}

              <div className="mt-6 flex justify-end gap-2">
                <button
                  onClick={handleAdd}
                  className="rounded bg-gray-600 px-4 py-2 hover:bg-gray-500"
                >
                  Zapisz
                </button>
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
