"use client";
import { useState, useEffect, useRef } from "react";
import Navbar from "@/components/ui/Navbar";
import UploadZone from "@/components/session/UploadZone";
import FeedbackCard from "@/components/session/FeedbackCard";
import ChatModal from "@/components/session/ChatModal";
import { sessionApi, type SessionResponse } from "@/lib/api";
import { getStoredUser, levelLabel } from "@/lib/auth";
import Link from "next/link";

export default function DashboardPage() {
  const [loading, setLoading] = useState(false);
  const [feedback, setFeedback] = useState<SessionResponse | null>(null);
  const [error, setError] = useState("");
  const [countdown, setCountdown] = useState(0);
  const [chatOpen, setChatOpen] = useState(false);
  const pendingFile = useRef<File | null>(null);
  const user = getStoredUser();

  // Countdown timer — when it hits 0, auto-retry with the pending file
  useEffect(() => {
    if (countdown <= 0) return;
    const timer = setTimeout(() => setCountdown((c) => c - 1), 1000);
    return () => clearTimeout(timer);
  }, [countdown]);

  useEffect(() => {
    if (countdown === 0 && pendingFile.current) {
      const file = pendingFile.current;
      pendingFile.current = null;
      handleFile(file);
    }
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [countdown]);

  async function handleFile(file: File) {
    setLoading(true);
    setError("");
    setFeedback(null);
    try {
      const res = await sessionApi.upload(file);
      setFeedback(res.data.data);
      setChatOpen(false);
    } catch (err: unknown) {
      const status = (err as { response?: { status?: number } })?.response?.status;
      if (status === 429) {
        pendingFile.current = file;
        setCountdown(62); // 60s window + 2s buffer
      } else {
        const msg =
          (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
          "Analysis failed. Please try again.";
        setError(msg);
      }
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="min-h-screen bg-slate-50">
      <Navbar />

      <main className="max-w-5xl mx-auto px-4 sm:px-6 py-8 space-y-8">
        {/* Welcome banner */}
        <div className="bg-white rounded-2xl border border-gray-100 shadow-sm px-6 py-5 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div>
            <h1 className="text-xl font-bold text-gray-900">
              Welcome back, {user?.fullName?.split(" ")[0]} 👋
            </h1>
            <p className="text-sm text-gray-500 mt-0.5">
              {user?.sport} · {user?.position} · {levelLabel(user?.experienceLevel ?? "")}
            </p>
          </div>
          <Link href="/history" className="text-sm text-indigo-600 font-medium hover:underline shrink-0">
            View history →
          </Link>
        </div>

        {/* Upload */}
        <section>
          <h2 className="text-base font-semibold text-gray-700 mb-3">
            Upload your stance photo
          </h2>
          <UploadZone onFile={handleFile} loading={loading || countdown > 0} />
        </section>

        {/* Rate limit countdown */}
        {countdown > 0 && (
          <div className="bg-amber-50 border border-amber-200 rounded-xl px-4 py-3 flex items-center gap-3">
            <div className="h-8 w-8 rounded-full border-4 border-amber-200 border-t-amber-500 animate-spin shrink-0" />
            <div>
              <p className="text-sm font-medium text-amber-800">
                AI coach is busy — auto-retrying in {countdown}s
              </p>
              <p className="text-xs text-amber-600 mt-0.5">
                Gemini free tier allows 15 requests/min. Your photo is queued.
              </p>
            </div>
          </div>
        )}

        {/* Error */}
        {error && (
          <div className="bg-red-50 border border-red-200 rounded-xl px-4 py-3 text-sm text-red-700">
            {error}
          </div>
        )}

        {/* Feedback */}
        {feedback && (
          <section>
            <div className="flex items-center justify-between mb-3">
              <h2 className="text-base font-semibold text-gray-700">Your Analysis</h2>
              <button
                onClick={() => setChatOpen(true)}
                className="flex items-center gap-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-medium rounded-xl transition"
              >
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                    d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                </svg>
                Chat with coach
              </button>
            </div>
            <FeedbackCard session={feedback} />
          </section>
        )}

        {/* Chat modal */}
        {chatOpen && feedback && (
          <ChatModal session={feedback} onClose={() => setChatOpen(false)} />
        )}
      </main>
    </div>
  );
}
