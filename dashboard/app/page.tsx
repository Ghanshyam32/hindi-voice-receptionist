"use client";

import { useEffect, useState } from "react";
// import { getAppointments } from "@/lib/api";
import { Appointment } from "@/lib/types";
import { getAppointments, cancelAppointment } from "@/lib/api";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { getSession, clearSession } from "@/lib/auth";

function toDateString(d: Date): string {
  return d.toLocaleDateString("en-CA", { timeZone: "Asia/Kolkata" });
}

function formatTime(iso: string): string {
  return new Date(iso).toLocaleTimeString("en-IN", {
    hour: "numeric",
    minute: "2-digit",
    timeZone: "Asia/Kolkata",
  });
}

export default function TodayPage() {
  const [date, setDate] = useState(""); // CHANGED: start with no date
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [now, setNow] = useState<number | null>(null);
  const router = useRouter();
  const [businessName, setBusinessName] = useState("");

  // CHANGED: set today's date after the page opens in the browser
  // Runs once in the browser: check login, then set today's date
  useEffect(() => {
    const session = getSession();
    if (!session) {
      router.replace("/login"); // not logged in → go to login
      return;
    }
    setBusinessName(session.businessName);
    setDate(toDateString(new Date()));
  }, [router]);

  useEffect(() => {
    if (!date) return; // CHANGED: wait until the date is set
    setLoading(true);
    setError(null);
    getAppointments(date)
      .then((list) => {
        setAppointments(list);
        setNow(Date.now()); // ✅ inside useEffect: allowed
      })
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, [date]);

  function shiftDay(days: number) {
    const d = new Date(date + "T00:00:00+05:30");
    d.setDate(d.getDate() + days);
    setDate(toDateString(d));
  }
  async function handleCancel(a: Appointment) {
    // Ask first, since cancelling can't be undone from here
    const ok = window.confirm(
      `Cancel ${a.customerName}'s appointment at ${formatTime(a.startsAt)}?`,
    );
    if (!ok) return;

    try {
      await cancelAppointment(a.id);
      // Remove it from the list on screen (the list only shows BOOKED ones)
      setAppointments((list) => list.filter((x) => x.id !== a.id));
    } catch (e) {
      alert((e as Error).message);
    }
  }

  function logout() {
    clearSession();
    router.replace("/login");
  }

  // ---- Numbers for the stats cards, calculated from the list we already have ----
  // const now = Date.now();
  // ---- Numbers for the stats cards ----
  const upcoming =
    now === null
      ? []
      : appointments.filter((a) => new Date(a.startsAt).getTime() > now);
  const next = upcoming[0]; // the list is already sorted by time, so the first one is the next one

  return (
    <main className="mx-auto max-w-md p-4">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">{businessName}</h1>
        <div className="flex gap-3 text-sm">
          <Link href="/settings" className="text-blue-600">
            Settings
          </Link>
          <button onClick={logout} className="text-gray-500">
            Log out
          </button>
        </div>
      </div>
      <p className="mb-4 text-gray-500">Appointments</p>

      <div className="mb-4 flex items-center justify-between rounded-xl bg-gray-100 p-2 text-gray-900">
        <button
          onClick={() => shiftDay(-1)}
          className="rounded-lg px-3 py-1 text-xl"
        >
          ‹
        </button>
        <input
          type="date"
          value={date}
          onChange={(e) => setDate(e.target.value)}
          className="bg-transparent text-center font-medium"
        />
        <button
          onClick={() => shiftDay(1)}
          className="rounded-lg px-3 py-1 text-xl"
        >
          ›
        </button>
      </div>

      {/* Stats cards */}
      {!loading && !error && (
        <div className="mb-4 grid grid-cols-2 gap-3">
          <div className="rounded-xl border p-3">
            <p className="text-sm text-gray-500">Bookings</p>
            <p className="text-2xl font-bold">{appointments.length}</p>
          </div>
          <div className="rounded-xl border p-3">
            <p className="text-sm text-gray-500">Next</p>
            <p className="text-2xl font-bold">
              {next ? formatTime(next.startsAt) : "—"}
            </p>
          </div>
        </div>
      )}

      {loading && <p className="text-gray-500">Loading…</p>}
      {error && <p className="text-red-600">{error}</p>}
      {!loading && !error && appointments.length === 0 && (
        <p className="text-gray-500">No appointments for this day.</p>
      )}

      <ul className="space-y-3">
        {appointments.map((a) => (
          <li key={a.id} className="rounded-xl border p-4 shadow-sm">
            <div className="flex items-center justify-between">
              <span className="text-lg font-semibold">
                {formatTime(a.startsAt)}
              </span>
              <span className="text-sm text-gray-500">{a.serviceName}</span>
            </div>
            <p className="mt-1 font-medium">{a.customerName}</p>
            <a
              href={`tel:${a.customerPhone}`}
              className="text-sm text-blue-600"
            >
              {a.customerPhone}
            </a>
            <button
              onClick={() => handleCancel(a)}
              className="mt-3 w-full rounded-lg border border-red-300 py-2 text-sm text-red-600"
            >
              Cancel appointment
            </button>
          </li>
        ))}
      </ul>
    </main>
  );
}
