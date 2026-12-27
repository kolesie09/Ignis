import { useEffect, useState } from "react";
import { apiFetch } from "../api/api";
import { Button } from "./Button.jsx";

export default function LinkCard({
  title,
  description,
  endpoint,
  path,
  confirmMessage,
}) {
  const [token, setToken] = useState(null);

  useEffect(() => {
    const fetchToken = async () => {
      try {
        const response = await apiFetch(endpoint);

        if (!response.ok) {
          console.error("Nie udało się pobrać danych użytkownika");
          return;
        }

        const data = await response.json();
        setToken(data.token);
      } catch (error) {
        console.error("Błąd pobierania danych użytkownika:", error);
      }
    };

    fetchToken();
  }, [endpoint]);

  const generateToken = async () => {
    if (token && !window.confirm(confirmMessage)) {
      return;
    }
    try {
      const response = await apiFetch(endpoint, {
        method: "POST",
      });

      if (!response.ok) {
        console.error("Nie udało się pobrać danych ");
        return;
      }

      const data = await response.json();
      setToken(data.token);
    } catch (error) {
      console.error("Błąd pobierania danych :", error);
    }
  };

  const copyLink = async () => {
    if (!navigator.clipboard) {
      alert("Nie można skopiować. Przytrzymaj link palcem i skopiuj ręcznie.");
      return;
    }

    try {
      await navigator.clipboard.writeText(responseLink);
      alert("Skopiowano link.");
    } catch (error) {
      console.error("Błąd kopiowania:", error);
      alert("Nie można skopiować. Przytrzymaj link palcem i skopiuj ręcznie.");
    }
  };
  const responseLink = token ? window.location.origin + path + token : null;

  return (
    <div className="mt-4 rounded-lg border border-gray-700 bg-gray-800 p-6 shadow">
      <h2>{title}</h2>
      <p>{description}</p>
      <p>
        <span className="font-semibold">Link: </span>{" "}
        {token ? responseLink : "Nie ma jeszcze linku"}
      </p>
      {token && (
        <Button className="mt-4 mr-2" onClick={copyLink}>
          Kopiuj link
        </Button>
      )}
      <Button className="mt-4 mr-2" onClick={generateToken}>
        {token ? "Wygeneruj nowy link" : "Wygeneruj link"}
      </Button>
    </div>
  );
}
