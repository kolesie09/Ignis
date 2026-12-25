import { useParams, Link } from "react-router-dom";
import { useEffect, useState } from "react";
import { apiFetch } from "../../api/api";
import { useAuth } from "../../context/AuthContext";
import { Button } from "@headlessui/react";
import { Pencil, Trash2, ArrowLeft, Plus } from "lucide-react";

function FirefighterCard() {
  const { id } = useParams();
  const [firefighter, setFirefighter] = useState(null);

  const [isRoleModalOpen, setIsRoleModalOpen] = useState(false);
  const { hasRole } = useAuth();
  const isSuperAdmin = hasRole("ROLE_SUPER_ADMIN");

  const [isAdminChecked, setIsAdminChecked] = useState(false);
  const [roleError, setRoleError] = useState("");

  const [error, setError] = useState(null);

  const [drivingLicences, setDrivingLicences] = useState([]);
  const [licencesForEmergency, setLicencesForEmergency] = useState([]);
  const [trainings, setTrainings] = useState([]);

  const [isLicencesModalOpen, setIsLicencesModalOpen] = useState(false);
  const [licenceTypes, setLicenceTypes] = useState([]);
  const [selectedTypeIds, setSelectedTypeIds] = useState([]);
  const [licenceError, setLicenceError] = useState("");

  const [isEmergencyModalOpen, setIsEmergencyModalOpen] = useState(false);
  const [emergencyError, setEmergencyError] = useState("");

  const [newLicenceNumber, setNewLicenceNumber] = useState("");
  const [newObtain, setNewObtain] = useState("");
  const [newRenewal, setNewRenewal] = useState("");

  const [isTrainingModalOpen, setIsTrainingModalOpen] = useState(false);
  const [trainingNames, setTrainingNames] = useState([]);
  const [newTrainingNameId, setNewTrainingNameId] = useState("");
  const [newDateTraining, setNewDateTraining] = useState("");
  const [newDateNextTraining, setNewDateNextTraining] = useState("");
  const [trainingError, setTrainingError] = useState("");

  useEffect(() => {
    const fetchDrivinglicence = async () => {
      try {
        const response = await apiFetch(
          `/api/firefighters/${id}/driving-licences`,
        );
        if (!response.ok) {
          setError("Nie udało się pobrać danych strażaka");
          return;
        }

        const data = await response.json();
        setDrivingLicences(data);
      } catch (error) {
        console.error("Błąd pobierania prawa jazdy strażaka:", error);
        setError("Wystąpił błąd podczas pobierania danych");
      }
    };

    const fetchLicencesForEmergency = async () => {
      try {
        const response = await apiFetch(
          `/api/firefighters/${id}/licences-for-emergency`,
        );
        if (!response.ok) {
          setError("Nie udało się pobrać danych strażaka");
          return;
        }

        const data = await response.json();
        setLicencesForEmergency(data);
      } catch (error) {
        console.error("Błąd pobierania prawa jazdy strażaka:", error);
        setError("Wystąpił błąd podczas pobierania danych");
      }
    };

    const fetchTrainings = async () => {
      try {
        const response = await apiFetch(`/api/firefighters/${id}/trainings`);
        if (!response.ok) {
          setError("Nie udało się pobrać danych strażaka");
          return;
        }

        const data = await response.json();
        setTrainings(data);
      } catch (error) {
        console.error("Błąd pobierania szkoleń strażaka:", error);
        setError("Wystąpił błąd podczas pobierania danych");
      }
    };

    fetchTrainings();
    fetchDrivinglicence();
    fetchLicencesForEmergency();
  }, [id]);

  const changeIsRoleModalOpen = () => {
    setIsAdminChecked(firefighter.roles.includes("ROLE_ADMIN"));
    setIsRoleModalOpen(true);
  };

  const handleSaveRole = async () => {
    setRoleError("");
    const method = isAdminChecked ? "PUT" : "DELETE";

    try {
      const response = await apiFetch(`/api/firefighters/${id}/admin`, {
        method,
      });

      if (!response.ok) {
        setRoleError("Nie udało się zmienić roli");
        return;
      }

      setIsRoleModalOpen(false);

      const withoutAdmin = firefighter.roles.filter(
        (role) => role !== "ROLE_ADMIN",
      );
      const newRoles = isAdminChecked
        ? [...withoutAdmin, "ROLE_ADMIN"]
        : withoutAdmin;

      setFirefighter({ ...firefighter, roles: newRoles });
    } catch (error) {
      console.error("Błąd zmiany roli:", error);
      setRoleError("Wystąpił błąd połączenia");
    }
  };

  const handleSaveLicences = async () => {
    setLicenceError("");

    try {
      const response = await apiFetch(
        `/api/firefighters/${id}/driving-licences`,
        {
          method: "PUT",
          body: JSON.stringify({ typeIds: selectedTypeIds }),
        },
      );
      if (!response.ok) {
        setLicenceError("Nie udało sie zmienić licencji");
        return;
      }
      const listResponse = await apiFetch(
        `/api/firefighters/${id}/driving-licences`,
      );
      setDrivingLicences(await listResponse.json());

      setIsLicencesModalOpen(false);
    } catch (error) {
      console.error("Błąd nadawania licencji:", error);
      setLicenceError("Wystąpił błąd połączenia");
    }
  };

  const handleAddlicenceForEmergency = async () => {
    setEmergencyError("");

    try {
      const response = await apiFetch(
        `/api/firefighters/${id}/licences-for-emergency`,
        {
          method: "POST",
          body: JSON.stringify({
            licenceNumber: newLicenceNumber,
            obtain: newObtain,
            renewal: newRenewal,
          }),
        },
      );

      if (!response.ok) {
        setEmergencyError(await response.text());
        return;
      }

      const listResponse = await apiFetch(
        `/api/firefighters/${id}/licences-for-emergency`,
      );
      setLicencesForEmergency(await listResponse.json());

      setNewLicenceNumber("");
      setNewObtain("");
      setNewRenewal("");
    } catch (error) {
      console.error("Błąd podczas dodawania licencji:", error);
      setEmergencyError("Wystąpił błąd połączenia");
    }
  };
  const handleAddTraining = async () => {
    setTrainingError("");
    if (!newTrainingNameId || !newDateTraining) {
      setTrainingError("Wybierz szkolenie i datę ukończenia.");
      return;
    }

    try {
      const response = await apiFetch(`/api/firefighters/${id}/trainings`, {
        method: "POST",
        body: JSON.stringify({
          trainingNameId: Number(newTrainingNameId),
          dateTraining: newDateTraining,
          dateNextTraining: newDateNextTraining || null,
        }),
      });

      if (!response.ok) {
        setTrainingError(
          (await response.text()) || "Nie udało się dodać szkolenia.",
        );
        return;
      }
      const listResponse = await apiFetch(`/api/firefighters/${id}/trainings`);
      setTrainings(await listResponse.json());

      setNewTrainingNameId("");
      setNewDateTraining("");
      setNewDateNextTraining("");
      setIsTrainingModalOpen(false);
    } catch (error) {
      console.error("Błąd podczas dodawania szkoleń: ", error);
      setTrainingError("Wystąpił błąd połączenia");
    }
  };

  const handleDeleteLicenceForEmergency = async (licenceId) => {
    if (!window.confirm("Usunąć tę wkładkę?")) return;
    setEmergencyError("");

    try {
      const response = await apiFetch(
        `/api/firefighters/${id}/licences-for-emergency/${licenceId}`,
        {
          method: "DELETE",
        },
      );

      if (!response.ok) {
        setEmergencyError(await response.text());
        return;
      }

      const listResponse = await apiFetch(
        `/api/firefighters/${id}/licences-for-emergency`,
      );
      setLicencesForEmergency(await listResponse.json());
    } catch (error) {
      console.error("Błąd podczas usuwania licencji:", error);
      setEmergencyError("Wystąpił błąd połączenia");
    }
  };

  const handleDeleteTraining = async (trainingId) => {
    if (!window.confirm("Usunąć to szkolenie?")) return;

    try {
      const response = await apiFetch(
        `/api/firefighters/${id}/trainings/${trainingId}`,
        { method: "DELETE" },
      );

      if (!response.ok) {
        alert((await response.text()) || "Nie udało się usunąć szkolenia.");
        return;
      }

      const listResponse = await apiFetch(`/api/firefighters/${id}/trainings`);
      setTrainings(await listResponse.json());
    } catch (error) {
      console.error("Błąd podczas usuwania szkolenia: ", error);
      alert("Wystąpił błąd połączenia");
    }
  };

  useEffect(() => {
    const fetchFirefighter = async () => {
      try {
        const response = await apiFetch(`/api/firefighters/${id}`);
        if (!response.ok) {
          setError("Nie udało się pobrać danych strażaka");
          return;
        }

        const data = await response.json();
        setFirefighter(data);
      } catch (error) {
        console.error("Błąd pobierania strażaków:", error);
        setError("Wystąpił błąd podczas pobierania danych");
      }
    };
    fetchFirefighter();
  }, [id]);

  const openLicencesModal = async () => {
    setLicenceError("");
    setIsLicencesModalOpen(true);
    try {
      const response = await apiFetch("/api/driving-licence-types");
      if (!response.ok) {
        setLicenceError("Nie udało się pobrać typów praw jazdy");
        return;
      }

      const data = await response.json();
      setLicenceTypes(data);

      setSelectedTypeIds(drivingLicences.map((licence) => licence.typeId));
    } catch (error) {
      console.error("Błąd pobierania typów praw jazdy:", error);
      setLicenceError("Wystąpił błąd podczas pobierania danych");
    }
  };

  const openTrainingModal = async () => {
    setTrainingError("");
    setIsTrainingModalOpen(true);
    setNewTrainingNameId("");
    setNewDateTraining("");
    setNewDateNextTraining("");
    try {
      const response = await apiFetch("/api/training-names");
      if (!response.ok) {
        setTrainingError("Nie udało się pobrać nazw szkoleń");
        return;
      }

      const data = await response.json();
      setTrainingNames(data);
    } catch (error) {
      console.error("Błąd podczas pobierania nazw szkoleń: ", error);
      setTrainingError("Wystąpił błąd podczas pobierania danych");
    }
  };

  const openEmergencyModal = () => {
    setEmergencyError("");
    setIsEmergencyModalOpen(true);
  };

  const today = new Date().toLocaleDateString("sv-SE");

  const currentLicence = licencesForEmergency
    .filter((licence) => licence.renewal >= today)
    .sort((a, b) => b.renewal.localeCompare(a.renewal))[0];

  if (error) return <p className="text-red-400">{error}</p>;
  if (!firefighter) return <p className="text-white">Ładowanie...</p>;
  return (
    <main className="mx-auto w-full max-w-6xl p-4 md:p-8">
      <Link
        to="/settings/firefighters"
        className="
          mb-6 inline-flex items-center gap-2
          text-sm text-slate-500
          transition hover:text-red-600
        "
      >
        <ArrowLeft size={18} />
        Wróć do listy strażaków
      </Link>

      <div className="p-6 text-gray-100">
        <h1 className="text-2xl font-bold">
          {firefighter.name} {firefighter.lastname}
        </h1>
        <div className="mt-4 flex flex-col gap-4 lg:flex-row lg:items-start">
          <div className="w-full max-w-md rounded-lg border border-gray-700 bg-gray-800 p-6 shadow">
            <dl className="grid grid-cols-[150px_1fr] gap-y-3">
              <dt className="text-gray-400">Login</dt>
              <dd>{firefighter.login}</dd>

              <dt className="text-gray-400">Nick</dt>
              <dd>{firefighter.nick}</dd>

              <dt className="text-gray-400">E-mail</dt>
              <dd>{firefighter.email}</dd>

              <dt className="text-gray-400">Status</dt>
              <dd>{firefighter.status}</dd>

              <dt className="text-gray-400">Jednostka</dt>
              <dd>{firefighter.fireStation}</dd>

              <dt className="text-gray-400">Role</dt>
              <dd>
                {firefighter.roles.join(" , ")}
                {isSuperAdmin && (
                  <Button
                    className="ml-2 align-middle"
                    onClick={changeIsRoleModalOpen}
                  >
                    <Pencil
                      size={18}
                      className="text-gray-400 hover:text-white "
                    />
                  </Button>
                )}
              </dd>

              <dt className="text-gray-400">Prawo jazdy</dt>
              <dd>
                {drivingLicences.length > 0
                  ? drivingLicences
                      .map((licenced) => licenced.typeName)
                      .join(", ")
                  : "brak"}
                <Button
                  onClick={openLicencesModal}
                  className="ml-2 align-middle"
                >
                  <Pencil
                    size={18}
                    className="text-gray-400 hover:text-white "
                  />
                </Button>
              </dd>
              <dt className="text-gray-400">
                Wkładka na pojazdy uprzywilejowane
              </dt>
              <dd>
                {currentLicence
                  ? `${currentLicence.licenceNumber}, ważna do ${currentLicence.renewal}`
                  : "brak"}
                <Button
                  onClick={openEmergencyModal}
                  className="ml-2 align-middle"
                >
                  <Pencil
                    size={18}
                    className="text-gray-400 hover:text-white "
                  />
                </Button>
              </dd>
            </dl>
          </div>
          <div className="flex-1 rounded-lg border border-gray-700 bg-gray-800 p-6 shadow">
            <div className="mb-4 flex items-center justify-between">
              <h2 className="text-lg font-bold">Szkolenia</h2>
              <Button onClick={openTrainingModal}>
                <Plus size={18} className="text-gray-400 hover:text-white" />
              </Button>
            </div>
            {trainings.length === 0 ? (
              <p className="text-center text-gray-400">Brak szkoleń</p>
            ) : (
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-gray-400">
                    <th className="pr-4">Nazwa</th>
                    <th className="pr-4">Ukończono</th>
                    <th className="pr-4">Ważne do</th>
                    <th className="pr-4"></th>
                  </tr>
                </thead>
                <tbody>
                  {trainings.map((t) => (
                    <tr key={t.id} className="border-t border-gray-700">
                      <td className="py-2 pr-4">{t.trainingName}</td>
                      <td className="py-2 pr-4 whitespace-nowrap">
                        {t.dateTraining}
                      </td>
                      <td className="py-2 pr-4 whitespace-nowrap">
                        {t.dateNextTraining ?? "bezterminowo"}
                      </td>
                      <td className="py-2 pr-4 text-right">
                        <Button onClick={() => handleDeleteTraining(t.id)}>
                          <Trash2
                            size={16}
                            className="text-gray-400 hover:text-red-500"
                          />
                        </Button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </div>
        {isRoleModalOpen && (
          <div className="fixed inset-0 flex items-center justify-center bg-black/60">
            <div className="w-full max-w-sm rounded-lg bg-gray-800 p-6 shadow-lg">
              <h2 className="text-xl font-bold">Zmiana roli</h2>

              <label className="mt-4 flex items-center gap-2">
                <input
                  type="checkbox"
                  checked={isAdminChecked}
                  onChange={(e) => setIsAdminChecked(e.target.checked)}
                />
                Administrator
              </label>
              {roleError && <p className="mt-2 text-red-400">{roleError}</p>}

              <div className="mt-6 flex justify-end gap-2">
                <button
                  onClick={handleSaveRole}
                  className="rounded bg-gray-600 px-4 py-2 hover:bg-gray-500"
                >
                  Dodaj
                </button>
                <button
                  onClick={() => setIsRoleModalOpen(false)}
                  className="rounded bg-gray-600 px-4 py-2 hover:bg-gray-500"
                >
                  Anuluj
                </button>
              </div>
            </div>
          </div>
        )}
        {isLicencesModalOpen && (
          <div className="fixed inset-0 flex items-center justify-center bg-black/60">
            <div className="w-full max-w-sm rounded-lg bg-gray-800 p-6 shadow-lg">
              <h2 className="text-xl font-bold">Kategorie prawa jazdy</h2>
              {licenceError && (
                <p className="mt-2 text-red-400">{licenceError}</p>
              )}
              <div className="mt-4">
                {licenceTypes.map((type) => (
                  <label key={type.id} className="flex items-center gap-2">
                    <input
                      type="checkbox"
                      checked={selectedTypeIds.includes(type.id)}
                      onChange={(e) => {
                        if (e.target.checked) {
                          setSelectedTypeIds([...selectedTypeIds, type.id]);
                        } else {
                          setSelectedTypeIds(
                            selectedTypeIds.filter(
                              (typeId) => typeId !== type.id,
                            ),
                          );
                        }
                      }}
                    />
                    {type.name}
                  </label>
                ))}
              </div>

              <div className="mt-6 flex justify-end gap-2">
                <button
                  onClick={
                    // Handle saving selected licences here
                    handleSaveLicences
                  }
                  className="rounded bg-gray-600 px-4 py-2 hover:bg-gray-500"
                >
                  Zapisz
                </button>
                <button
                  onClick={() => setIsLicencesModalOpen(false)}
                  className="rounded bg-gray-600 px-4 py-2 hover:bg-gray-500"
                >
                  Anuluj
                </button>
              </div>
            </div>
          </div>
        )}
        {isEmergencyModalOpen && (
          <div className="fixed inset-0 flex items-center justify-center bg-black/60">
            <div className="w-full max-w-md rounded-lg bg-gray-800 p-6 shadow-lg">
              <h2 className="text-xl font-bold">Wkładka</h2>
              {emergencyError && (
                <p className="mt-2 text-red-400">{emergencyError}</p>
              )}
              <div className="mt-4 mb-4">
                {licencesForEmergency.length > 0 ? (
                  <ul className="space-y-2">
                    {licencesForEmergency.map((licence) => (
                      <li key={licence.id}>
                        {licence.licenceNumber} — {licence.obtain} do{" "}
                        {licence.renewal}
                        <Button
                          onClick={() =>
                            handleDeleteLicenceForEmergency(licence.id)
                          }
                          className="ml-2 align-middle"
                        >
                          <Trash2
                            size={16}
                            className="text-gray-400 hover:text-red-400"
                          />
                        </Button>
                      </li>
                    ))}
                  </ul>
                ) : (
                  <p className="text-gray-400">Brak wpisów</p>
                )}
              </div>
              <p>Numer zezwolenia</p>
              <input
                className="border rounded-lg w-full"
                value={newLicenceNumber}
                type="text"
                maxLength={20}
                onChange={(e) => setNewLicenceNumber(e.target.value)}
              />
              <p>Data otrzymania</p>
              <input
                className="border rounded-lg w-full"
                value={newObtain}
                type="date"
                onChange={(e) => setNewObtain(e.target.value)}
              />

              <p>Data zakończenia</p>
              <input
                className="border rounded-lg w-full"
                value={newRenewal}
                type="date"
                onChange={(e) => setNewRenewal(e.target.value)}
              />
              <div className="mt-6 flex justify-end gap-2">
                <button
                  onClick={handleAddlicenceForEmergency}
                  className="rounded bg-gray-600 px-4 py-2 hover:bg-gray-500"
                >
                  Dodaj
                </button>
                <button
                  onClick={() => setIsEmergencyModalOpen(false)}
                  className="rounded bg-gray-600 px-4 py-2 hover:bg-gray-500"
                >
                  Zamknij
                </button>
              </div>
            </div>
          </div>
        )}
        {isTrainingModalOpen && (
          <div className="fixed inset-0 flex items-center justify-center bg-black/60">
            <div className="w-full max-w-md rounded-lg bg-gray-800 p-6 shadow-lg">
              <h2 className="text-xl font-bold">Dodaj szkolenie</h2>
              {trainingError && (
                <p className="mt-2 text-red-400">{trainingError}</p>
              )}
              <select
                value={newTrainingNameId}
                onChange={(e) => setNewTrainingNameId(e.target.value)}
                className="mt-4 w-full rounded-lg border bg-gray-800"
              >
                <option value="">— wybierz szkolenie —</option>
                {trainingNames.map((n) => (
                  <option key={n.id} value={n.id}>
                    {n.name}
                  </option>
                ))}
              </select>

              <p>Data ukończenia</p>
              <input
                className="border rounded-lg w-full"
                value={newDateTraining}
                type="date"
                onChange={(e) => setNewDateTraining(e.target.value)}
              />
              <p>Data ważności do</p>
              <input
                className="border rounded-lg w-full"
                value={newDateNextTraining}
                type="date"
                onChange={(e) => setNewDateNextTraining(e.target.value)}
              />
              <div className="mt-6 flex justify-end gap-2">
                <button
                  onClick={handleAddTraining}
                  className="rounded bg-gray-600 px-4 py-2 hover:bg-gray-500"
                >
                  Dodaj
                </button>
                <button
                  onClick={() => setIsTrainingModalOpen(false)}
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

export default FirefighterCard;
