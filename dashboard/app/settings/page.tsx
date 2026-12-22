"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { getServices, createService, getWorkingHours } from "@/lib/api";
import { ServiceItem, WorkingHoursSlot } from "@/lib/types";

const DAY_HI: Record<string, string> = {
  MONDAY: "सोमवार",
  TUESDAY: "मंगलवार",
  WEDNESDAY: "बुधवार",
  THURSDAY: "गुरुवार",
  FRIDAY: "शुक्रवार",
  SATURDAY: "शनिवार",
  SUNDAY: "रविवार",
};

export default function SettingsPage() {
  const [services, setServices] = useState<ServiceItem[]>([]);
  const [hours, setHours] = useState<WorkingHoursSlot[]>([]);
  const [error, setError] = useState<string | null>(null);

  // Form fields for "add service"
  const [name, setName] = useState("");
  const [nameHi, setNameHi] = useState("");
  const [durationMin, setDurationMin] = useState(30);
  const [priceInr, setPriceInr] = useState(0);

  // Load services and hours once, when the page opens
  useEffect(() => {
    getServices()
      .then(setServices)
      .catch((e) => setError(e.message));
    getWorkingHours()
      .then(setHours)
      .catch((e) => setError(e.message));
  }, []);

  async function handleAdd(e: React.FormEvent) {
    e.preventDefault(); // stop the browser from reloading the page on submit
    try {
      const created = await createService({
        name,
        nameHi,
        durationMin,
        priceInr,
      });
      setServices((list) => [...list, created]); // add the new one to the list on screen
      setName("");
      setNameHi("");
      setDurationMin(30);
      setPriceInr(0); // clear the form
    } catch (err) {
      setError((err as Error).message);
    }
  }

  return (
    <main className="mx-auto max-w-md p-4">
      <Link href="/" className="text-sm text-blue-600">
        ‹ Appointments
      </Link>
      <h1 className="mt-2 mb-4 text-2xl font-bold">Settings</h1>

      {error && <p className="mb-4 text-red-600">{error}</p>}

      {/* ---------- Services ---------- */}
      <h2 className="mb-2 text-lg font-semibold">Services</h2>
      <ul className="mb-4 space-y-2">
        {services.map((s) => (
          <li key={s.id} className="flex justify-between rounded-xl border p-3">
            <div>
              <p className="font-medium">{s.name}</p>
              <p className="text-sm text-gray-500">{s.nameHi}</p>
            </div>
            <div className="text-right text-sm">
              <p>₹{s.priceInr}</p>
              <p className="text-gray-500">{s.durationMin} min</p>
            </div>
          </li>
        ))}
      </ul>

      {/* Add service form */}
      <form
        onSubmit={handleAdd}
        className="mb-8 space-y-2 rounded-xl border p-3"
      >
        <p className="font-medium">Add a service</p>
        <input
          required
          placeholder="Name (English)"
          value={name}
          onChange={(e) => setName(e.target.value)}
          className="w-full rounded-lg border p-2"
        />
        <input
          placeholder="नाम (हिंदी)"
          value={nameHi}
          onChange={(e) => setNameHi(e.target.value)}
          className="w-full rounded-lg border p-2"
        />
        <div className="flex gap-2">
          <label className="flex-1 text-sm">
            Minutes
            <input
              type="number"
              min={5}
              max={480}
              value={durationMin}
              onChange={(e) => setDurationMin(Number(e.target.value))}
              className="w-full rounded-lg border p-2"
            />
          </label>
          <label className="flex-1 text-sm">
            Price ₹
            <input
              type="number"
              min={0}
              value={priceInr}
              onChange={(e) => setPriceInr(Number(e.target.value))}
              className="w-full rounded-lg border p-2"
            />
          </label>
        </div>
        <button
          type="submit"
          className="w-full rounded-lg bg-blue-600 py-2 text-white"
        >
          Add service
        </button>
      </form>

      {/* ---------- Working hours (view only for now) ---------- */}
      <h2 className="mb-2 text-lg font-semibold">Working hours</h2>
      <ul className="space-y-1">
        {hours.map((h, i) => (
          <li
            key={i}
            className="flex justify-between rounded-lg border p-2 text-sm"
          >
            <span>{DAY_HI[h.dayOfWeek] ?? h.dayOfWeek}</span>
            <span>
              {h.openTime.slice(0, 5)} – {h.closeTime.slice(0, 5)}
            </span>
          </li>
        ))}
      </ul>
    </main>
  );
}
