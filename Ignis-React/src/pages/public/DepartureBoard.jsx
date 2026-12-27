import { useParams } from "react-router-dom";
import { useEffect, useState, useCallback } from "react";
const API_URL = import.meta.env.VITE_API_URL;

export default function DepartureBoard() {
  const { token } = useParams();
  const [board, setBoard] = useState(null);
  const [error, setError] = useState("");

  const fetchBoard = useCallback(async () => {
    try {
      const response = await fetch(`${API_URL}/api/public/board/${token}`);

      if (!response.ok) {
        setError(await response.text());
        return;
      }

      setBoard(await response.json());
    } catch (error) {
      console.error("Brak połączenia z serwerem: ", error);
      setError("Brak połączenia z serwerem.");
    }
  }, [token]);

  useEffect(() => {
    fetchBoard();
  }, [fetchBoard]);

  return (
    <div>
      {error && <h2>error</h2>}
      {board && <pre>{JSON.stringify(board, null, 2)}</pre>}
    </div>
  );
}
