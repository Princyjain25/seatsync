const API_BASE = "/api/v1";

function getToken(): string | null {
  if (typeof window === "undefined") return null;
  return localStorage.getItem("token");
}

async function request<T>(
  path: string,
  options: RequestInit = {}
): Promise<T> {
  const token = getToken();
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...(options.headers as Record<string, string>),
  };
  if (token) headers["Authorization"] = `Bearer ${token}`;

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: res.statusText }));
    throw new Error(err.message || "Request failed");
  }
  return res.json();
}

export const api = {
  // Auth
  register: (body: any) => request("/auth/register", { method: "POST", body: JSON.stringify(body) }),
  login: (body: any) => request<any>("/auth/login", { method: "POST", body: JSON.stringify(body) }),

  // Events
  getEvents: (params = "") => request<any>(`/events${params ? "?" + params : ""}`),
  getEvent: (id: number) => request<any>(`/events/${id}`),
  getSeatMap: (id: number) => request<any>(`/events/${id}/seats`),

  // Bookings
  holdSeats: (body: any) => request<any>("/bookings/hold", { method: "POST", body: JSON.stringify(body) }),
  confirmBooking: (body: any) => request<any>("/bookings/confirm", { method: "POST", body: JSON.stringify(body) }),
  getBooking: (ref: string) => request<any>(`/bookings/${ref}`),
  getUserBookings: (userId: number) => request<any>(`/bookings/user/${userId}`),
  cancelBooking: (ref: string) => request<any>(`/bookings/${ref}`, { method: "DELETE" }),

  // Payments
  createOrder: (bookingRef: string) =>
    request<any>("/payments/create-order", { method: "POST", body: JSON.stringify({ bookingRef }) }),

  // AI
  recommend: (query: string) =>
    request<any>("/ai/recommend", { method: "POST", body: JSON.stringify({ query }) }),
};
