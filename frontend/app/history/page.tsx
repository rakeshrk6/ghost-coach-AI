"use client";
import { useEffect, useState } from "react";
import Navbar from "@/components/ui/Navbar";
import SessionCard from "@/components/session/SessionCard";
import ScoreChart from "@/components/session/ScoreChart";
import LoadingSpinner from "@/components/ui/LoadingSpinner";
import { sessionApi, type SessionResponse } from "@/lib/api";
import Link from "next/link";

export default function HistoryPage() {
  const [sessions, setSessions] = useState<SessionResponse[]>([]);
  const [scores, setScores] = useState<number[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    async function load() {
      setLoading(true);
      try {
        const [sessRes, progressRes] = await Promise.all([
          sessionApi.list(page, 10),
          sessionApi.progress(),
        ]);
        setSessions(sessRes.data.data.content);
        setTotalPages(sessRes.data.data.totalPages);
        setScores(progressRes.data.data);
      } catch {
        setError("Failed to load session history.");
      } finally {
        setLoading(false);
      }
    }
    load();
  }, [page]);

  return (
    <div className="min-h-screen bg-slate-50">
      <Navbar />

      <main className="max-w-5xl mx-auto px-4 sm:px-6 py-8 space-y-8">
        <h1 className="text-2xl font-bold text-gray-900">Session History</h1>

        {/* Progress chart */}
        {scores.length > 0 && (
          <div className="bg-white rounded-2xl border border-gray-100 shadow-sm p-6">
            <h2 className="text-sm font-semibold text-gray-600 mb-4 uppercase tracking-wide">
              Score Progression
            </h2>
            <ScoreChart scores={scores} />
          </div>
        )}

        {loading && <LoadingSpinner text="Loading sessions…" />}

        {error && (
          <p className="text-sm text-red-600 bg-red-50 border border-red-200 rounded-xl px-4 py-3">
            {error}
          </p>
        )}

        {!loading && !error && sessions.length === 0 && (
          <div className="text-center py-20 text-gray-400">
            <p className="text-4xl mb-4">🏏</p>
            <p className="text-lg font-medium text-gray-600">No sessions yet</p>
            <p className="text-sm mt-1">
              Go to{" "}
              <Link href="/dashboard" className="text-indigo-600 hover:underline">
                Analyse
              </Link>{" "}
              to upload your first stance photo.
            </p>
          </div>
        )}

        {/* Session list */}
        <div className="space-y-4">
          {sessions.map((s) => (
            <SessionCard key={s.id} session={s} />
          ))}
        </div>

        {/* Pagination */}
        {totalPages > 1 && (
          <div className="flex justify-center gap-3">
            <button
              disabled={page === 0}
              onClick={() => setPage((p) => p - 1)}
              className="px-4 py-2 text-sm rounded-lg border border-gray-300 disabled:opacity-40 hover:border-indigo-400 transition"
            >
              ← Previous
            </button>
            <span className="px-4 py-2 text-sm text-gray-500">
              {page + 1} / {totalPages}
            </span>
            <button
              disabled={page >= totalPages - 1}
              onClick={() => setPage((p) => p + 1)}
              className="px-4 py-2 text-sm rounded-lg border border-gray-300 disabled:opacity-40 hover:border-indigo-400 transition"
            >
              Next →
            </button>
          </div>
        )}
      </main>
    </div>
  );
}
