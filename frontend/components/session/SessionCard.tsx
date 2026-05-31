"use client";
import { useState } from "react";
import type { SessionResponse } from "@/lib/api";
import ScoreBadge from "@/components/ui/ScoreBadge";
import FeedbackCard from "./FeedbackCard";
import ChatModal from "./ChatModal";

interface Props {
  session: SessionResponse;
}

function formatDate(iso: string) {
  return new Intl.DateTimeFormat("en-IN", {
    day: "numeric",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  }).format(new Date(iso));
}

export default function SessionCard({ session }: Props) {
  const [expanded, setExpanded] = useState(false);
  const [chatOpen, setChatOpen] = useState(false);

  return (
    <>
      <div className="bg-white border border-gray-100 rounded-2xl shadow-sm overflow-hidden">
        <button
          onClick={() => setExpanded((v) => !v)}
          className="w-full text-left flex items-center gap-4 px-5 py-4 hover:bg-gray-50 transition"
        >
          {/* eslint-disable-next-line @next/next/no-img-element */}
          <img
            src={session.imageUrl}
            alt="Stance thumbnail"
            className="w-16 h-16 rounded-xl object-cover shrink-0"
          />

          <div className="flex-1 min-w-0">
            <p className="text-xs text-gray-400">{formatDate(session.createdAt)}</p>
            <p className="text-sm font-medium text-gray-800 mt-0.5 line-clamp-1">
              {session.priorityFix}
            </p>
          </div>

          <div className="flex items-center gap-3 shrink-0">
            <ScoreBadge score={Number(session.overallScore)} />
            <span className="text-gray-400 text-sm">{expanded ? "▲" : "▼"}</span>
          </div>
        </button>

        {expanded && (
          <div className="border-t border-gray-100">
            <FeedbackCard session={session} />
            <div className="border-t border-gray-100 px-5 py-3">
              <button
                onClick={() => setChatOpen(true)}
                className="flex items-center gap-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-medium rounded-xl transition"
              >
                <svg className="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                    d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                </svg>
                Chat with coach
              </button>
            </div>
          </div>
        )}
      </div>

      {chatOpen && (
        <ChatModal session={session} onClose={() => setChatOpen(false)} />
      )}
    </>
  );
}
