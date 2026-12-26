import { useState } from "react";
import { apiFetch } from "../api/api";

export function useCardSigning(onSigned) {
  const [signTarget, setSignTarget] = useState(null);
  const [mySignature, setMySignature] = useState(null);
  const [signError, setSignError] = useState("");
  const [signing, setSigning] = useState(false);

  const openSignModal = async (card) => {
    setSignError("");
    try {
      const response = await apiFetch("/api/users/me/signature");
      if (!response.ok) {
        alert("Nie udało się pobrać podpisu.");
        return;
      }
      const data = await response.json();
      setMySignature(data.signature);
      setSignTarget(card);
    } catch {
      alert("Brak połączenia z serwerem.");
    }
  };

  const handleSign = async (newSignature) => {
    setSigning(true);
    setSignError("");
    try {
      const response = await apiFetch(
        `/api/departure-cards/${signTarget.id}/sign`,
        {
          method: "POST",
          body: JSON.stringify(newSignature ? { signature: newSignature } : {}),
        },
      );

      if (!response.ok) {
        const message = await response.text();
        setSignError(message || "Nie udało się podpisać karty.");
        return;
      }

      setSignTarget(null);
      await onSigned();
    } catch {
      setSignError("Brak połączenia z serwerem.");
    } finally {
      setSigning(false);
    }
  };

  const closeSignModal = () => setSignTarget(null);

  return {
    signTarget,
    mySignature,
    signError,
    signing,
    openSignModal,
    handleSign,
    closeSignModal,
  };
}
