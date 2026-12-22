// Same fields as AppointmentResponse in Spring Boot
export type Appointment = {
  id: string;
  serviceName: string;
  customerName: string;
  customerPhone: string;
  startsAt: string; // e.g. "2026-12-24T11:00:00+05:30"
  endsAt: string;
  status: "BOOKED" | "CANCELLED" | "COMPLETED" | "NO_SHOW";
};

export type ServiceItem = {
  id: string;
  name: string;
  nameHi: string | null;
  durationMin: number;
  priceInr: number;
};

export type WorkingHoursSlot = {
  dayOfWeek: string; // "MONDAY"
  openTime: string; // "10:00:00"
  closeTime: string;
};
