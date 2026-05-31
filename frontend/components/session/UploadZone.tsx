"use client";
import { useRef, useState } from "react";

interface Props {
  onFile: (file: File) => void;
  loading: boolean;
}

export default function UploadZone({ onFile, loading }: Props) {
  const inputRef = useRef<HTMLInputElement>(null);
  const [preview, setPreview] = useState<string | null>(null);
  const [dragOver, setDragOver] = useState(false);

  function handleFile(file: File) {
    if (!file.type.match(/image\/(jpeg|png)/)) {
      alert("Only JPEG and PNG images are accepted.");
      return;
    }
    if (file.size > 5 * 1024 * 1024) {
      alert("File must be under 5 MB.");
      return;
    }
    const url = URL.createObjectURL(file);
    setPreview(url);
    onFile(file);
  }

  function onInputChange(e: React.ChangeEvent<HTMLInputElement>) {
    const file = e.target.files?.[0];
    if (file) handleFile(file);
  }

  function onDrop(e: React.DragEvent) {
    e.preventDefault();
    setDragOver(false);
    const file = e.dataTransfer.files?.[0];
    if (file) handleFile(file);
  }

  return (
    <div
      onDragOver={(e) => { e.preventDefault(); setDragOver(true); }}
      onDragLeave={() => setDragOver(false)}
      onDrop={onDrop}
      onClick={() => !loading && inputRef.current?.click()}
      className={`relative flex flex-col items-center justify-center border-2 border-dashed rounded-2xl transition cursor-pointer min-h-56 ${
        dragOver
          ? "border-indigo-400 bg-indigo-50"
          : "border-gray-300 hover:border-indigo-400 hover:bg-gray-50 bg-white"
      } ${loading ? "cursor-not-allowed opacity-70" : ""}`}
    >
      <input
        ref={inputRef}
        type="file"
        accept="image/jpeg,image/png"
        onChange={onInputChange}
        className="hidden"
      />

      {preview ? (
        // eslint-disable-next-line @next/next/no-img-element
        <img
          src={preview}
          alt="Stance preview"
          className="max-h-64 max-w-full rounded-xl object-contain p-2"
        />
      ) : (
        <div className="text-center px-6 py-10">
          <div className="mx-auto mb-4 w-14 h-14 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-500 text-2xl">
            📸
          </div>
          <p className="text-sm font-medium text-gray-700">
            Drop your stance photo here or click to browse
          </p>
          <p className="mt-1 text-xs text-gray-400">JPEG or PNG · max 5 MB</p>
        </div>
      )}

      {loading && (
        <div className="absolute inset-0 flex flex-col items-center justify-center bg-white/80 rounded-2xl gap-3">
          <div className="h-10 w-10 rounded-full border-4 border-indigo-200 border-t-indigo-600 animate-spin" />
          <p className="text-sm text-indigo-600 font-medium">Analysing your stance…</p>
        </div>
      )}
    </div>
  );
}
