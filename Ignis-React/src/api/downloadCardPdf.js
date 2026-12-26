import { apiFetch } from "./api";

export const downloadCardPdf = async (card) => {
  const response = await apiFetch(`/api/departure-cards/${card.id}/pdf`);

  if (!response.ok) {
    throw new Error("Nie udało się pobrać PDF karty.");
  }

  const blob = await response.blob();
  const url = URL.createObjectURL(blob);

  const link = document.createElement("a");
  link.href = url;
  link.download = `karta-${card.departureNumber}-${card.departureDate.slice(0, 4)}.pdf`;
  link.click();

  setTimeout(() => URL.revokeObjectURL(url), 1000);
};
