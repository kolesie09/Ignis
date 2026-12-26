export const countFirefighters = (places, driver, commander) => {
  const placesNumber = Number(places);

  if (!Number.isFinite(placesNumber)) {
    return 0;
  }
  return Math.max(placesNumber - (driver && driver === commander ? 1 : 2), 0);
};
