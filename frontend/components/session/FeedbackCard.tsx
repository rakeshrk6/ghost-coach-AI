import type { SessionResponse } from "@/lib/api";
import ScoreBadge from "@/components/ui/ScoreBadge";

interface Props {
  session: SessionResponse;
}

const confidenceColor: Record<string, string> = {
  HIGH: "text-emerald-600 bg-emerald-50",
  MEDIUM: "text-amber-600 bg-amber-50",
  LOW: "text-red-600 bg-red-50",
};

export default function FeedbackCard({ session }: Props) {
  return (
    <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
      {/* Header */}
      <div className="flex items-center justify-between px-6 py-4 border-b border-gray-100 bg-gradient-to-r from-indigo-600 to-indigo-500">
        <h2 className="text-white font-semibold text-lg">Coaching Report</h2>
        <div className="flex items-center gap-3">
          <span
            className={`text-xs font-semibold px-2.5 py-0.5 rounded-full ${confidenceColor[session.confidenceLevel]}`}
          >
            {session.confidenceLevel} confidence
          </span>
          <ScoreBadge score={Number(session.overallScore)} size="lg" />
        </div>
      </div>

      <div className="grid md:grid-cols-2 gap-0 divide-y md:divide-y-0 md:divide-x divide-gray-100">
        {/* Image + Priority Fix */}
        <div className="p-6 flex flex-col gap-4">
          {/* eslint-disable-next-line @next/next/no-img-element */}
          <img
            src={session.imageUrl}
            alt="Your stance"
            className="w-full rounded-xl object-cover max-h-64"
          />

          <div className="rounded-xl bg-indigo-50 border border-indigo-100 p-4">
            <p className="text-xs font-semibold text-indigo-500 uppercase tracking-wider mb-1">
              Priority Fix
            </p>
            <p className="text-sm text-indigo-900 font-medium">{session.priorityFix}</p>
          </div>

          <div className="rounded-xl bg-amber-50 border border-amber-100 p-4">
            <p className="text-xs font-semibold text-amber-600 uppercase tracking-wider mb-1">
              Drill to Practice
            </p>
            <p className="text-sm text-amber-900">{session.drillSuggestion}</p>
          </div>
        </div>

        {/* Strengths + Areas */}
        <div className="p-6 flex flex-col gap-5">
          <div>
            <h3 className="text-xs font-semibold text-emerald-600 uppercase tracking-wider mb-2">
              Strengths
            </h3>
            <ul className="space-y-2">
              {session.strengths.map((s, i) => (
                <li key={i} className="flex items-start gap-2 text-sm text-gray-700">
                  <span className="text-emerald-500 mt-0.5 shrink-0">✓</span>
                  {s}
                </li>
              ))}
            </ul>
          </div>

          <div>
            <h3 className="text-xs font-semibold text-red-500 uppercase tracking-wider mb-2">
              Areas to Improve
            </h3>
            <ul className="space-y-2">
              {session.areasToImprove.map((a, i) => (
                <li key={i} className="flex items-start gap-2 text-sm text-gray-700">
                  <span className="text-red-400 mt-0.5 shrink-0">→</span>
                  {a}
                </li>
              ))}
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
}
