import React, { useRef, useState } from "react";

export default function SignatureModal({
  signature,
  title,
  onClose,
  onConfirm,
  error,
  disabled = false,
}) {
  const canvasRef = useRef(null);
  const drawingRef = useRef(false);
  const [hasDrawn, setHasDrawn] = useState(false);

  const getPoint = (e) => {
    const canvas = canvasRef.current;
    const rect = canvas.getBoundingClientRect();
    return {
      x: (e.clientX - rect.left) * (canvas.width / rect.width),
      y: (e.clientY - rect.top) * (canvas.height / rect.height),
    };
  };

  const handlePointerDown = (e) => {
    const canvas = canvasRef.current;
    const ctx = canvas.getContext("2d");
    const { x, y } = getPoint(e);

    ctx.lineWidth = 3;
    ctx.lineCap = "round";
    ctx.lineJoin = "round";
    ctx.strokeStyle = "#000";
    ctx.beginPath();
    ctx.moveTo(x, y);

    canvas.setPointerCapture(e.pointerId);
    drawingRef.current = true;
  };

  const handlePointerMove = (e) => {
    if (!drawingRef.current) {
      return;
    }
    const ctx = canvasRef.current.getContext("2d");
    const { x, y } = getPoint(e);
    ctx.lineTo(x, y);
    ctx.stroke();
    setHasDrawn(true);
  };

  const handlePointerUp = () => {
    drawingRef.current = false;
  };

  const handleClear = () => {
    const canvas = canvasRef.current;
    canvas.getContext("2d").clearRect(0, 0, canvas.width, canvas.height);
    setHasDrawn(false);
  };

  const handleConfirm = () => {
    if (signature) {
      onConfirm(null);
      return;
    }
    onConfirm(canvasRef.current.toDataURL("image/png"));
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
      <div className="w-full max-w-lg rounded-2xl border border-slate-700 bg-slate-900 p-6 shadow-xl">
        <h2 className="mb-4 text-xl font-semibold text-white">{title}</h2>

        {signature ? (
          <>
            <p className="mb-2 text-sm text-slate-300">Twój podpis:</p>
            <img
              src={signature}
              alt="Podpis"
              className="w-full rounded-xl bg-white"
            />
          </>
        ) : (
          <>
            <p className="mb-2 text-sm text-slate-300">
              Złóż podpis palcem lub myszką. Zostanie zapisany w Twoim profilu.
            </p>
            <canvas
              ref={canvasRef}
              width={600}
              height={200}
              onPointerDown={handlePointerDown}
              onPointerMove={handlePointerMove}
              onPointerUp={handlePointerUp}
              onPointerCancel={handlePointerUp}
              className="w-full aspect-[3/1] rounded-xl bg-white touch-none cursor-crosshair"
            />
          </>
        )}

        {error && <p className="mt-3 text-sm text-red-400">{error}</p>}

        <div className="mt-6 flex justify-end gap-3">
          <button
            type="button"
            onClick={onClose}
            className="rounded-xl border border-slate-600 px-4 py-2 text-slate-200 hover:bg-slate-800"
          >
            Anuluj
          </button>
          {!signature && (
            <button
              type="button"
              onClick={handleClear}
              className="rounded-xl border border-slate-600 px-4 py-2 text-slate-200 hover:bg-slate-800"
            >
              Wyczyść
            </button>
          )}
          <button
            type="button"
            onClick={handleConfirm}
            disabled={disabled || (!signature && !hasDrawn)}
            className="rounded-xl bg-green-600 px-4 py-2 text-white hover:bg-green-700 disabled:cursor-not-allowed disabled:bg-gray-500"
          >
            Podpisz kartę
          </button>
        </div>
      </div>
    </div>
  );
}
