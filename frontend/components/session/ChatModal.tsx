"use client";
import { useEffect } from "react";
import ChatPanel from "./ChatPanel";
import type { SessionResponse } from "@/lib/api";

interface Props {
  session: SessionResponse;
  onClose: () => void;
}

export default function ChatModal({ session, onClose }: Props) {
  useEffect(() => {
    function onKey(e: KeyboardEvent) {
      if (e.key === "Escape") onClose();
    }
    document.addEventListener("keydown", onKey);
    return () => document.removeEventListener("keydown", onKey);
  }, [onClose]);

  useEffect(() => {
    document.body.style.overflow = "hidden";
    return () => {
      document.body.style.overflow = "";
    };
  }, []);

  return (
    <div className="fixed inset-0 z-50 flex items-end sm:items-center justify-center p-0 sm:p-4">
      {/* Backdrop */}
      <div
        className="absolute inset-0 bg-black/50 backdrop-blur-sm"
        onClick={onClose}
      />

      {/* Modal — flex col, hard height cap, overflow clipped */}
      <div className="relative w-full sm:max-w-3xl bg-white sm:rounded-2xl shadow-2xl flex flex-col h-[95dvh] sm:h-[85vh] overflow-hidden">
        {/* Fixed top header */}
        <div className="shrink-0 flex items-center justify-between px-5 py-4 border-b border-gray-100 bg-white">
          <div>
            <p className="text-sm font-semibold text-gray-900">Ghost Coach</p>
            <p className="text-xs text-gray-400 mt-0.5">
              Score {session.overallScore}/10 ·{" "}
              {session.confidenceLevel.toLowerCase()} confidence
            </p>
          </div>
          <button
            onClick={onClose}
            className="p-2 rounded-lg text-gray-400 hover:text-gray-600 hover:bg-gray-100 transition"
            aria-label="Close"
          >
            <svg
              className="w-4 h-4"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M6 18L18 6M6 6l12 12"
              />
            </svg>
          </button>
        </div>

        {/* ChatPanel fills all remaining space */}
        <ChatPanel sessionId={session.id} fullHeight />
      </div>
    </div>
  );
}
