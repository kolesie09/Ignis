import { useParams } from "react-router-dom";
import { useEffect, useState } from "react";
import { apiFetch } from "../../api/api";

function FirefighterCard() {
  const { id } = useParams();
  const [firefighter, setFirefighter] = useState(null);

  const [error, setError] = useState(null);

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

  useEffect(() => {
    fetchFirefighter();
  }, [id]);

  if (error) return <p className="text-red-400">{error}</p>;
  if (!firefighter) return <p>Ładowanie...</p>;
  return (
    <div className="p-6 text-gray-100">
      <h1 className="text-2xl font-bold">
        {firefighter.name} {firefighter.lastname}
      </h1>

      <div className="mt-4 max-w-xl rounded-lg border border-gray-700 bg-gray-800 p-6 shadow">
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
          <dd>{firefighter.roles.join(", ")}</dd>
        </dl>
      </div>
    </div>
  );
}

export default FirefighterCard;
