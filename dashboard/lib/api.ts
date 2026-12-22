// import { Appointment } from "./types";
import { Appointment, ServiceItem, WorkingHoursSlot } from "./types";

const API = process.env.NEXT_PUBLIC_API_URL;
const BUSINESS_ID = process.env.NEXT_PUBLIC_BUSINESS_ID;

// GET /api/businesses/{id}/appointments?date=2026-12-24
export async function getAppointments(date: string): Promise<Appointment[]> {
  const res = await fetch(
    `${API}/api/businesses/${BUSINESS_ID}/appointments?date=${date}`,
  );
  if (!res.ok) {
    throw new Error(`Failed to load appointments (${res.status})`);
  }
  return res.json();
}

export async function cancelAppointment(
  appointmentId: string,
): Promise<Appointment> {
  const res = await fetch(
    `${API}/api/businesses/${BUSINESS_ID}/appointments/${appointmentId}/cancel`,
    { method: "POST" },
  );
  if (!res.ok) {
    throw new Error(`Failed to cancel (${res.status})`);
  }
  return res.json();
}

// GET /api/businesses/{id}/services
export async function getServices(): Promise<ServiceItem[]> {
  const res = await fetch(`${API}/api/businesses/${BUSINESS_ID}/services`);
  if (!res.ok) throw new Error(`Failed to load services (${res.status})`);
  return res.json();
}

// POST /api/businesses/{id}/services
export async function createService(
  service: Omit<ServiceItem, "id">,
): Promise<ServiceItem> {
  const res = await fetch(`${API}/api/businesses/${BUSINESS_ID}/services`, {
    method: "POST",
    headers: { "Content-Type": "application/json" }, // tells Spring the body is JSON
    body: JSON.stringify(service), // JS object → JSON text
  });
  if (!res.ok) throw new Error(`Failed to add service (${res.status})`);
  return res.json();
}

// GET /api/businesses/{id}/working-hours
export async function getWorkingHours(): Promise<WorkingHoursSlot[]> {
  const res = await fetch(`${API}/api/businesses/${BUSINESS_ID}/working-hours`);
  if (!res.ok) throw new Error(`Failed to load working hours (${res.status})`);
  return res.json();
}
