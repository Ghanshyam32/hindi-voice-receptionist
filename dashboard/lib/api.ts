import { Appointment } from "./types";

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
