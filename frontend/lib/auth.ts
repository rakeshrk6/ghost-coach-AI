import Cookies from "js-cookie";
import type { AuthResponse } from "./api";

const TOKEN_KEY = "gc_token";
const USER_KEY = "gc_user";

export function saveSession(auth: AuthResponse) {
  Cookies.set(TOKEN_KEY, auth.token, { expires: 7, sameSite: "strict" });
  Cookies.set(USER_KEY, JSON.stringify(auth), { expires: 7, sameSite: "strict" });
}

export function clearSession() {
  Cookies.remove(TOKEN_KEY);
  Cookies.remove(USER_KEY);
}

export function getStoredUser(): AuthResponse | null {
  const raw = Cookies.get(USER_KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw) as AuthResponse;
  } catch {
    return null;
  }
}

export function isAuthenticated(): boolean {
  return Boolean(Cookies.get(TOKEN_KEY));
}

export function levelLabel(level: string): string {
  return level.charAt(0) + level.slice(1).toLowerCase();
}
