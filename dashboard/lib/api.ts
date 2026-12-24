import { Appointment, ServiceItem, WorkingHoursSlot } from "./types";
import { getSession, clearSession, Session } from "./auth";

const API = process.env.NEXT_PUBLIC_API_URL;

// ---------- One helper for every logged-in request ----------
async function apiFetch(path: string, options: RequestInit = {}) {
  const session = getSession();

  const res = await fetch(`${API}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(session ? { Authorization: `Bearer ${session.token}` } : {}),
      ...options.headers,
    },
  });

  // Not logged in, or token expired → back to the login page
  if (res.status === 401) {
    clearSession();
    window.location.href = "/login";
    throw new Error("Please log in again");
  }
  if (!res.ok) {
    throw new Error(`Request failed (${res.status})`);
  }
  return res.json();
}

// The logged-in owner's business ID (comes from the login, not from .env anymore)
function biz(): string {
  return getSession()?.businessId ?? "";
}

// ---------- Login ----------
export async function login(email: string, password: string): Promise<Session> {
  const res = await fetch(`${API}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email, password }),
  });
  if (!res.ok) throw new Error("Wrong email or password");
  return res.json(); // { token, businessId, businessName }
}

// ---------- Appointments ----------
export function getAppointments(date: string): Promise<Appointment[]> {
  return apiFetch(`/api/businesses/${biz()}/appointments?date=${date}`);
}

export function cancelAppointment(appointmentId: string): Promise<Appointment> {
  return apiFetch(
    `/api/businesses/${biz()}/appointments/${appointmentId}/cancel`,
    { method: "POST" },
  );
}

// ---------- Settings ----------
export function getServices(): Promise<ServiceItem[]> {
  return apiFetch(`/api/businesses/${biz()}/services`);
}

export function createService(
  service: Omit<ServiceItem, "id">,
): Promise<ServiceItem> {
  return apiFetch(`/api/businesses/${biz()}/services`, {
    method: "POST",
    body: JSON.stringify(service),
  });
}

export function getWorkingHours(): Promise<WorkingHoursSlot[]> {
  return apiFetch(`/api/businesses/${biz()}/working-hours`);
}
