export function formatDate(date) {
  if (!date) {
    return "Brak danych";
  }

  return new Date(`${date}T00:00:00`).toLocaleDateString("pl-PL", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  });
}

export function formatDateRange(from, to) {
  if (from === to) {
    return formatDate(from);
  }

  if (from.slice(0, 7) === to.slice(0, 7)) {
    return `${formatDate(from).slice(0, 2)}-${formatDate(to)}`;
  }

  return `${formatDate(from)} – ${formatDate(to)}`;
}
