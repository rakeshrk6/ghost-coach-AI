interface Props {
  score: number;
  size?: "sm" | "lg";
}

export default function ScoreBadge({ score, size = "sm" }: Props) {
  const color =
    score >= 8 ? "text-emerald-600 bg-emerald-50 ring-emerald-200"
    : score >= 6 ? "text-amber-600 bg-amber-50 ring-amber-200"
    : "text-red-600 bg-red-50 ring-red-200";

  return (
    <span
      className={`inline-flex items-center font-bold ring-1 ring-inset rounded-full ${color} ${
        size === "lg" ? "text-2xl px-4 py-1" : "text-sm px-2.5 py-0.5"
      }`}
    >
      {score.toFixed(1)}
    </span>
  );
}
