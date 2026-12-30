import { Button } from "./Button";
import { downloadCardPdf } from "../api/downloadCardPdf";
import { useState } from "react";

export default function DownloadPdfButton({ card }) {
  const [downloading, setDownloading] = useState(false);

  const handleDownloadPdf = async () => {
    setDownloading(true);
    try {
      await downloadCardPdf(card);
    } catch (error) {
      alert(error.message);
    } finally {
      setDownloading(false);
    }
  };
  return (
    <Button type="button" onClick={handleDownloadPdf} disabled={downloading}>
      {downloading ? "Pobieranie...." : "Pobierz PDF"}
    </Button>
  );
}
