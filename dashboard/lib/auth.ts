// Saves the login in the browser's localStorage (survives page refresh)

export type Session = {
  token: string;
  businessId: string;
  businessName: string;
};

const KEY = "receptionist_session";

export function saveSession(s: Session) {
  localStorage.setItem(KEY, JSON.stringify(s));
}

export function getSession(): Session | null {
  const raw = localStorage.getItem(KEY);
  return raw ? (JSON.parse(raw) as Session) : null;
}

export function clearSession() {
  localStorage.removeItem(KEY);
}
