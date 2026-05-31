"use client";
import { useEffect, useRef, useState } from "react";
import { chatApi, type ChatMessage } from "@/lib/api";

interface Props {
  sessionId: string;
  /** When true, panel fills parent height (modal). When false, caps message list at 288px (card). */
  fullHeight?: boolean;
}

function renderMarkdown(text: string): React.ReactNode {
  // Split on **bold** spans, preserve everything else as-is (whitespace-pre-wrap handles newlines)
  return text
    .split(/(\*\*[^*]+\*\*)/g)
    .map((part, i) =>
      part.startsWith("**") && part.endsWith("**") ? (
        <strong key={i}>{part.slice(2, -2)}</strong>
      ) : (
        part
      ),
    );
}

export default function ChatPanel({ sessionId, fullHeight = false }: Props) {
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [input, setInput] = useState("");
  const [sending, setSending] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    chatApi
      .getMessages(sessionId)
      .then((res) => setMessages(res.data.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [sessionId]);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, sending]);

  async function send() {
    const text = input.trim();
    if (!text || sending) return;
    setInput("");
    setError("");
    setSending(true);

    const optimisticId = `tmp-${Date.now()}`;
    setMessages((prev) => [
      ...prev,
      {
        id: optimisticId,
        role: "USER",
        content: text,
        createdAt: new Date().toISOString(),
      },
    ]);

    try {
      const res = await chatApi.sendMessage(sessionId, text);
      setMessages((prev) => [
        ...prev.filter((m) => m.id !== optimisticId),
        {
          id: optimisticId,
          role: "USER",
          content: text,
          createdAt: new Date().toISOString(),
        },
        res.data.data,
      ]);
    } catch {
      setMessages((prev) => prev.filter((m) => m.id !== optimisticId));
      setError("Failed to send. Please try again.");
    } finally {
      setSending(false);
    }
  }

  // fullHeight: panel is a flex-1 item inside the modal — fills remaining space,
  // message list scrolls. Default: message list capped at max-h-72 (used in SessionCard).
  return (
    <div
      className={
        fullHeight
          ? "flex-1 flex flex-col min-h-0 overflow-hidden"
          : "flex flex-col"
      }
    >
      {/* Sub-header — always fixed */}
      <div className="shrink-0 px-5 py-3 bg-indigo-50 border-t border-indigo-100">
        <p className="text-xs font-semibold text-indigo-600 uppercase tracking-wider">
          Chat with your coach
        </p>
        <p className="text-xs text-indigo-400 mt-0.5">
          Ask anything about this session
        </p>
      </div>

      {/* Message list */}
      <div
        className={`flex flex-col gap-3 px-5 py-4 overflow-y-auto ${
          fullHeight ? "flex-1 min-h-0" : "max-h-72"
        }`}
      >
        {loading && (
          <p className="text-xs text-gray-400 text-center py-4">Loading…</p>
        )}

        {!loading && messages.length === 0 && (
          <div className="text-center py-6 text-gray-400">
            <p className="text-sm">No messages yet.</p>
            <p className="text-xs mt-1">
              Try: "How do I fix my elbow position?" or "Give me a warm-up
              drill."
            </p>
          </div>
        )}

        {messages.map((msg) => (
          <div
            key={msg.id}
            className={`flex ${msg.role === "USER" ? "justify-end" : "justify-start"}`}
          >
            <div
              className={`max-w-[80%] rounded-2xl px-4 py-2.5 text-sm leading-relaxed whitespace-pre-wrap ${
                msg.role === "USER"
                  ? "bg-indigo-600 text-white rounded-br-sm"
                  : "bg-gray-100 text-gray-800 rounded-bl-sm"
              }`}
            >
              {renderMarkdown(msg.content)}
            </div>
          </div>
        ))}

        {sending && (
          <div className="flex justify-start">
            <div className="bg-gray-100 rounded-2xl rounded-bl-sm px-4 py-3">
              <span className="flex gap-1 items-center">
                <span className="w-1.5 h-1.5 bg-gray-400 rounded-full animate-bounce [animation-delay:0ms]" />
                <span className="w-1.5 h-1.5 bg-gray-400 rounded-full animate-bounce [animation-delay:150ms]" />
                <span className="w-1.5 h-1.5 bg-gray-400 rounded-full animate-bounce [animation-delay:300ms]" />
              </span>
            </div>
          </div>
        )}

        <div ref={bottomRef} />
      </div>

      {/* Error */}
      {error && (
        <p className="shrink-0 text-xs text-red-500 px-5 pb-1">{error}</p>
      )}

      {/* Input — always fixed at bottom */}
      <div className="shrink-0 flex gap-2 px-5 pt-3 pb-5 border-t border-gray-100 bg-white">
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === "Enter" && !e.shiftKey) {
              e.preventDefault();
              send();
            }
          }}
          placeholder="Ask your coach…"
          disabled={sending}
          className="flex-1 text-sm border border-gray-200 rounded-xl px-3 py-2.5 focus:outline-none focus:ring-1 focus:ring-indigo-500 focus:border-indigo-500 disabled:opacity-50 text-gray-900 placeholder:text-gray-400"
        />
        <button
          onClick={send}
          disabled={!input.trim() || sending}
          className="px-4 cursor-pointer py-2.5 bg-indigo-600 text-white text-sm font-medium rounded-xl hover:bg-indigo-700 disabled:opacity-40 transition shrink-0"
        >
          Send
        </button>
      </div>
    </div>
  );
}
