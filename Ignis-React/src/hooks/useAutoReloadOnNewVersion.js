import { useEffect } from "react";

const CHECK_INTERVAL = 10 * 60 * 1000;

export function useAutoReloadOnNewVersion() {
  useEffect(() => {
    const checkVersion = async () => {
      const currentScript = document.querySelector(
        'script[type="module"][src*="/assets/"]',
      );

      if (!currentScript) {
        return;
      }

      const currentSrc = currentScript.getAttribute("src");

      try {
        const response = await fetch("/", { cache: "no-store" });

        if (!response.ok) {
          return;
        }

        const html = await response.text();

        if (!html.includes(currentSrc)) {
          window.location.reload();
        }
      } catch {
        // brak sieci - spróbujemy przy następnym sprawdzeniu
      }
    };

    const intervalId = setInterval(checkVersion, CHECK_INTERVAL);
    checkVersion();
    return () => clearInterval(intervalId);
  }, []);
}
