export const apiFetch = async (url, options = {}) => {
  const token = localStorage.getItem("token");
  const fireStationId = localStorage.getItem("fireStationId");
  const API_URL = import.meta.env.VITE_API_URL;
  const response = await fetch(`${API_URL}${url}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(token && { Authorization: `Bearer ${token}` }),
      ...(fireStationId && { "X-Fire-Station-Id": fireStationId }),
      ...options.headers,
    },
  });

  if (response.status === 401) {
    window.dispatchEvent(new Event("auth:unauthorized"));
  }

  return response;
};
