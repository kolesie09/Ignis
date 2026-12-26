import React, { useCallback, useEffect, useState } from "react";
import { apiFetch } from "../api/api";
import SignatureModal from "../components/SignatureModal.jsx";
import { useCardSigning } from "../hooks/useCardSigning";
import { Card, CardBody } from "../components/Card.jsx";
import { Button } from "../components/Button.jsx";
import { Input } from "../components/Inputs.jsx";
import { quick, rows } from "../data/mock.js";
import {
  Folder,
  FileText,
  ChevronRight,
  MoreVertical,
  Plus,
  Signature,
} from "lucide-react";
import { AvatarStack } from "../components/Avatar.jsx";

export default function Home({ setSelected, setOpenRight }) {
  const [cardsToSign, setCardsToSign] = useState([]);

  const fetchCardsToSign = useCallback(async () => {
    try {
      const response = await apiFetch("/api/departure-cards/to-sign");
      if (!response.ok) {
        return;
      }
      setCardsToSign(await response.json());
    } catch {
      // brak połączenia – strona główna działa dalej, po prostu bez tej sekcji
    }
  }, []);

  useEffect(() => {
    fetchCardsToSign();
  }, [fetchCardsToSign]);

  const {
    signTarget,
    mySignature,
    signError,
    signing,
    openSignModal,
    handleSign,
    closeSignModal,
  } = useCardSigning(fetchCardsToSign);
  return (
    <div className="grid gap-4">
      {cardsToSign.length > 0 && (
        <Card>
          <CardBody className="p-4">
            <h3 className="mb-3 text-sm font-semibold text-zinc-900 dark:text-zinc-100">
              Karty do podpisania
            </h3>
            <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-3">
              {cardsToSign.map((c) => (
                <div
                  key={c.id}
                  className="rounded-2xl border border-zinc-200 dark:border-zinc-800 bg-zinc-50 dark:bg-zinc-900/40 p-4"
                >
                  <div className="mb-2 flex items-center gap-2">
                    <Signature className="h-5 w-5 text-zinc-500" />
                    <p className="font-medium text-zinc-900 dark:text-zinc-100">
                      Karta wyjazdu nr {c.departureNumber}
                    </p>
                  </div>
                  <p className="text-sm text-zinc-500 dark:text-zinc-400">
                    {c.typeCardName} • {c.incidentName}
                  </p>
                  <p className="text-sm text-zinc-500 dark:text-zinc-400">
                    {c.placeName}
                  </p>
                  <p className="text-sm text-zinc-500 dark:text-zinc-400">
                    {c.departureDate}, {c.hourDeparture?.slice(0, 5)} –{" "}
                    {c.hourReturn?.slice(0, 5)}
                  </p>
                  <button
                    onClick={() => openSignModal(c)}
                    className="mt-3 w-full rounded-xl bg-green-600 px-4 py-2 text-white hover:bg-green-700"
                  >
                    Podpisz
                  </button>
                </div>
              ))}
            </div>
          </CardBody>
        </Card>
      )}
      {/* Quick Access */}
      <Card>
        <CardBody className="p-4">
          <div className="flex items-center justify-between mb-3">
            <h3 className="text-sm font-semibold text-zinc-900 dark:text-zinc-100">
              Szybki dostęp
            </h3>
          </div>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
            {quick.map((q) => (
              <div
                key={q.id}
                className="rounded-2xl border border-zinc-200 dark:border-zinc-800 bg-zinc-50 dark:bg-zinc-900/40 p-4 hover:bg-zinc-100 dark:hover:bg-zinc-900 cursor-pointer"
              >
                <div className="flex items-center gap-3">
                  {q.icon === "file" ? (
                    <FileText className="h-6 w-6 text-indigo-600" />
                  ) : (
                    <Folder className="h-6 w-6 text-indigo-600" />
                  )}
                  <div>
                    <p className="text-sm font-medium text-zinc-900 dark:text-zinc-100">
                      {q.name}
                    </p>
                    <p className="text-xs text-zinc-500 dark:text-zinc-400">
                      {q.info}
                    </p>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </CardBody>
      </Card>

      {/* Breadcrumbs + Add New */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2 text-sm text-zinc-500 dark:text-zinc-400">
          <span className="text-zinc-700 dark:text-zinc-200">Home</span>
          <ChevronRight className="h-4 w-4" />
          <span>Wyjazdy</span>
          <ChevronRight className="h-4 w-4" />
          <span className="text-zinc-700 dark:text-zinc-200">2025</span>
        </div>
        <Button icon={Plus} variant="primary">
          Dodaj nowy
        </Button>
      </div>

      <Card>
        <CardBody className="p-0 text-white">
          <div className="grid grid-cols-2 md:grid-cols-4 gap-3 p-4">
            <div className="rounded-2xl border border-zinc-200 dark:border-zinc-800 bg-zinc-50 dark:bg-zinc-900/40 p-4 hover:bg-zinc-100 dark:hover:bg-zinc-900 cursor-pointer">
              <p className="text-center">WYDARZENIE</p>
              <p>Miejsce: Boczna 4</p>
              <p>Data: 2025-01-01</p>
              <p>Uczestnicy: 10</p>
              <p>Zapisani: 5</p>
              <p>
                Opis: <br />
                To jest opis wydarzenia.
              </p>
              <Button
                className="flex mt-2 w-full items-center justify-center hover:bg-indigo-700 hover:text-white"
                variant="primary"
              >
                Zapisz się
              </Button>
            </div>
          </div>
        </CardBody>
      </Card>

      {/* Table */}
      <Card>
        <CardBody className="overflow-x-auto p-0">
          <table className="min-w-full text-sm">
            <thead>
              <tr className="text-left text-zinc-500 dark:text-zinc-400">
                <th className="py-3 pl-5 pr-6">Nazwa</th>
                <th className="py-3 pr-6">Udostępnianie</th>
                <th className="py-3 pr-6">Czas</th>
                <th className="py-3 pr-6">Modyfikacja</th>
                <th className="py-3 pr-5 text-right"></th>
              </tr>
            </thead>
            <tbody>
              {rows.map((r, idx) => (
                <tr
                  key={r.id}
                  className={`border-t border-zinc-200 dark:border-zinc-800 hover:bg-zinc-50 dark:hover:bg-zinc-900/40 ${
                    idx % 2 === 0
                      ? "bg-white dark:bg-zinc-900"
                      : "bg-white dark:bg-zinc-900"
                  }`}
                >
                  <td className="py-3 pl-5 pr-6">
                    <div className="flex flex-col">
                      <span className="font-medium text-zinc-900 dark:text-zinc-100">
                        {r.name}
                      </span>
                      <span className="text-xs text-zinc-500 dark:text-zinc-400">
                        {r.location} • {r.type} • {r.vehicle}
                      </span>
                    </div>
                  </td>
                  <td className="py-3 pr-6">
                    <AvatarStack names={r.members} />
                  </td>
                  <td className="py-3 pr-6">{r.duration}</td>
                  <td className="py-3 pr-6">{r.modified}</td>
                  <td className="py-3 pr-5 text-right">
                    <button
                      onClick={() => {
                        setSelected(r);
                        setOpenRight(true);
                      }}
                      className="p-2 rounded-lg hover:bg-zinc-100 dark:hover:bg-zinc-800"
                    >
                      <MoreVertical className="h-4 w-4" />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </CardBody>
      </Card>
      {signTarget && (
        <SignatureModal
          signature={mySignature}
          title={`Podpisz kartę wyjazdu nr ${signTarget.departureNumber}`}
          onClose={closeSignModal}
          onConfirm={handleSign}
          error={signError}
          disabled={signing}
        />
      )}
    </div>
  );
}
