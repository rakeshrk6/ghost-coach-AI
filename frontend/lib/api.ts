import axios from "axios";
import Cookies from "js-cookie";

const api = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080",
  headers: { "Content-Type": "application/json" },
});

api.interceptors.request.use((config) => {
  const token = Cookies.get("gc_token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      Cookies.remove("gc_token");
      Cookies.remove("gc_user");
      window.location.href = "/auth/login";
    }
    return Promise.reject(err);
  }
);

export default api;

// ── Auth ──────────────────────────────────────────────────────────────────
export interface AuthResponse {
  token: string;
  tokenType: string;
  userId: string;
  fullName: string;
  email: string;
  sport: string;
  position: string;
  experienceLevel: "BEGINNER" | "INTERMEDIATE" | "ADVANCED";
}

export const authApi = {
  register: (data: {
    fullName: string;
    email: string;
    password: string;
    sport: string;
    position: string;
    experienceLevel: string;
  }) => api.post<{ data: AuthResponse }>("/api/auth/register", data),

  login: (data: { email: string; password: string }) =>
    api.post<{ data: AuthResponse }>("/api/auth/login", data),

  me: () => api.get<{ data: AuthResponse }>("/api/users/me"),
};

// ── Sessions ──────────────────────────────────────────────────────────────
export interface SessionResponse {
  id: string;
  imageUrl: string;
  overallScore: number;
  strengths: string[];
  areasToImprove: string[];
  priorityFix: string;
  drillSuggestion: string;
  confidenceLevel: "LOW" | "MEDIUM" | "HIGH";
  createdAt: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const sessionApi = {
  upload: (file: File) => {
    const form = new FormData();
    form.append("file", file);
    return api.post<{ data: SessionResponse }>("/api/sessions/upload", form, {
      headers: { "Content-Type": "multipart/form-data" },
    });
  },

  list: (page = 0, size = 10) =>
    api.get<{ data: PageResponse<SessionResponse> }>("/api/sessions", {
      params: { page, size },
    }),

  get: (id: string) =>
    api.get<{ data: SessionResponse }>(`/api/sessions/${id}`),

  progress: () =>
    api.get<{ data: number[] }>("/api/sessions/progress"),
};

// ── Chat ──────────────────────────────────────────────────────────────────
export interface ChatMessage {
  id: string;
  role: "USER" | "ASSISTANT";
  content: string;
  createdAt: string;
}

export const chatApi = {
  getMessages: (sessionId: string) =>
    api.get<{ data: ChatMessage[] }>(`/api/sessions/${sessionId}/chat`),

  sendMessage: (sessionId: string, message: string) =>
    api.post<{ data: ChatMessage }>(`/api/sessions/${sessionId}/chat`, { message }),
};
