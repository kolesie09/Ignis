export default function CountTile({
  label,
  value,
  warnIfZero,
  vertical = false,
}) {
  const color = warnIfZero && value === 0 ? "text-red-500" : "text-green-400";
  const layout = vertical
    ? "flex-col-reverse items-center justify-center"
    : "items-center justify-between";

  return (
    <div
      className={`flex ${layout} rounded-2xl border border-zinc-800 bg-zinc-900 p-3 md:p-1`}
    >
      <p className="text-sm uppercase text-zinc-400 md:tracking-wide">
        {label}
      </p>
      <p className={`text-5xl font-bold md:text-3xl ${color}`}>{value}</p>
    </div>
  );
}
