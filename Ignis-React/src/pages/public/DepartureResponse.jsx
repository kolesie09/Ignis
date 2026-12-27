import { useParams } from "react-router-dom";
import { useEffect, useState, useCallback } from "react";
import { CircleCheck, CircleX } from "lucide-react";
import { Button } from "@headlessui/react";
const API_URL = import.meta.env.VITE_API_URL;

export default function DepartureResponse() {
  const { token } = useParams();
  const [status, setStatus] = useState(null);
  const [error, setError] = useState("");
  const time = status?.respondedAt?.slice(11, 16);

  const sendRequest = useCallback(
    async (sendMethod) => {
      try {
        const response = await fetch(
          `${API_URL}/api/public/responses/${token}`,
          {
            method: sendMethod,
          },
        );

        if (!response.ok) {
          setError(await response.text());
          return;
        }

        setStatus(await response.json());
        setError("");
      } catch (error) {
        console.error("Brak połączenia z serwerem: ", error);
        setError("Brak połączenia z serwerem.");
      }
    },
    [token],
  );

  useEffect(() => {
    sendRequest("POST");
  }, [sendRequest]);

  return (
    <div className="flex min-h-screen items-center justify-center bg-zinc-950 p-6 text-zinc-100">
      <div className="w-full max-w-sm rounded-2xl border border-zinc-800 bg-zinc-900 p-8 text-center">
        {error && (
          <div className="rounded-lg border border-red-700 bg-red-900/30 p-4 text-red-300">
            {error}
          </div>
        )}

        {!error && !status && (
          <p className="text-zinc-400">Wysyłanie zgłoszenia…</p>
        )}

        {status?.active && (
          <div className="flex flex-col items-center gap-4">
            <CircleCheck size={72} className="text-green-500" />
            <h1 className="text-2xl font-bold text-green-400">
              Jedziesz do remizy
            </h1>
            <p className="text-lg">{status.firefighterName}</p>
            <p className="text-sm text-zinc-400">Zgłoszono o {time}</p>
            <Button
              className="w-full py-3 bg-red-700 rounded-lg hover:bg-red-800"
              onClick={() => sendRequest("DELETE")}
            >
              Jednak nie jadę
            </Button>
          </div>
        )}
        {status && !status.active && (
          <div className="flex flex-col items-center gap-4">
            <CircleX size={72} className="text-red-500" />
            <h1 className="text-2xl font-bold text-red-400">
              Nie jedziesz do remizy
            </h1>
            <p className="text-lg">{status.firefighterName}</p>

            <Button
              className="w-full py-3 bg-green-700 rounded-lg hover:bg-green-800"
              onClick={() => sendRequest("POST")}
            >
              Jednak jadę
            </Button>
          </div>
        )}
      </div>
    </div>
  );
}
