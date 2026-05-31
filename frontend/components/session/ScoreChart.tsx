"use client";
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  ReferenceLine,
} from "recharts";

interface Props {
  scores: number[];
}

export default function ScoreChart({ scores }: Props) {
  if (scores.length < 2) {
    return (
      <p className="text-sm text-gray-400 text-center py-6">
        Upload at least 2 sessions to see your progress chart.
      </p>
    );
  }

  const data = scores.map((score, i) => ({ session: `#${i + 1}`, score: Number(score) }));
  const avg = scores.reduce((a, b) => a + Number(b), 0) / scores.length;

  return (
    <div className="h-52">
      <ResponsiveContainer width="100%" height="100%">
        <LineChart data={data} margin={{ top: 5, right: 20, left: -20, bottom: 5 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
          <XAxis dataKey="session" tick={{ fontSize: 11 }} />
          <YAxis domain={[0, 10]} tick={{ fontSize: 11 }} />
          <Tooltip
            contentStyle={{ borderRadius: 8, fontSize: 12 }}
            formatter={(v) => [Number(v).toFixed(1), "Score"]}
          />
          <ReferenceLine y={avg} stroke="#94a3b8" strokeDasharray="4 2" label={{ value: `avg ${avg.toFixed(1)}`, fontSize: 10, fill: "#94a3b8" }} />
          <Line
            type="monotone"
            dataKey="score"
            stroke="#6366f1"
            strokeWidth={2.5}
            dot={{ fill: "#6366f1", r: 4 }}
            activeDot={{ r: 6 }}
          />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}
