export const countFirefighters = (places, driver, commander) =>
  Math.max(Number(places) - (driver && driver === commander ? 1 : 2), 0);
