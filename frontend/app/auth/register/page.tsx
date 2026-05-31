"use client";
import { useState } from "react";
import { useForm, Controller } from "react-hook-form";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { authApi } from "@/lib/api";
import { saveSession } from "@/lib/auth";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";

interface FormValues {
  fullName: string;
  email: string;
  password: string;
  sport: string;
  position: string;
  experienceLevel: string;
}

const CRICKET_POSITIONS = [
  "Opening Batsman",
  "Middle-Order Batsman",
  "Wicket Keeper",
  "All-Rounder",
  "Fast Bowler",
  "Spin Bowler",
  "Fielding Specialist",
];

export default function RegisterPage() {
  const router = useRouter();
  const [serverError, setServerError] = useState("");
  const {
    register,
    control,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ defaultValues: { sport: "Cricket" } });

  async function onSubmit(values: FormValues) {
    setServerError("");
    try {
      const res = await authApi.register(values);
      saveSession(res.data.data);
      router.push("/dashboard");
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data
          ?.message || "Registration failed. Please try again.";
      setServerError(msg);
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-indigo-50 to-slate-100 px-4 py-6 sm:py-10">
      <div className="w-full max-w-md bg-white rounded-2xl shadow-lg p-5 sm:p-8">
        <div className="mb-6 sm:mb-8 text-center">
          <h1 className="text-2xl sm:text-3xl font-bold text-gray-900">
            <span className="text-indigo-600">Ghost</span>Coach
          </h1>
          <p className="text-gray-500 text-sm">Create your player profile</p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-0">
          <div className="relative pb-5">
            <Label className="text-gray-700 mb-2" htmlFor="fullName">
              Full Name
            </Label>
            <Input
              id="fullName"
              {...register("fullName", { required: "Full name is required" })}
              className="h-10 text-gray-900 placeholder:text-gray-500 focus-visible:ring-1 focus-visible:ring-indigo-500"
              placeholder="Virat Kohli"
            />
            {errors.fullName && (
              <p className="absolute left-0 bottom-1 text-xs text-red-500">
                {errors.fullName.message}
              </p>
            )}
          </div>

          <div className="relative pb-5">
            <Label className="text-gray-700 mb-2" htmlFor="email">
              Email
            </Label>
            <Input
              id="email"
              type="email"
              {...register("email", { required: "Email is required" })}
              className="h-10 text-gray-900 placeholder:text-gray-500 focus-visible:ring-1 focus-visible:ring-indigo-500"
              placeholder="you@example.com"
            />
            {errors.email && (
              <p className="absolute left-0 bottom-1 text-xs text-red-500">
                {errors.email.message}
              </p>
            )}
          </div>

          <div className="relative pb-5">
            <Label className="text-gray-700 mb-2" htmlFor="password">
              Password
            </Label>
            <Input
              id="password"
              type="password"
              {...register("password", {
                required: "Password is required",
                minLength: { value: 8, message: "At least 8 characters" },
              })}
              className="h-10 text-gray-900 placeholder:text-gray-500 focus-visible:ring-1 focus-visible:ring-indigo-500"
              placeholder="min. 8 characters"
            />
            {errors.password && (
              <p className="absolute left-0 bottom-1 text-xs text-red-500">
                {errors.password.message}
              </p>
            )}
          </div>

          <div className="relative pb-5">
            <Label className="text-gray-700 mb-2">Sport</Label>
            <Input
              {...register("sport")}
              value="Cricket"
              readOnly
              className="h-10 bg-gray-50 text-gray-500 cursor-not-allowed border-gray-200"
            />
          </div>

          <div className="relative pb-5">
            <Label className="text-gray-700 mb-2">Position / Role</Label>
            <Controller
              control={control}
              name="position"
              rules={{ required: "Position is required" }}
              render={({ field }) => (
                <Select value={field.value} onValueChange={field.onChange}>
                  <SelectTrigger className="w-full h-10 text-gray-900 focus-visible:ring-1 focus-visible:ring-indigo-500">
                    <SelectValue placeholder="Select your position" />
                  </SelectTrigger>
                  <SelectContent>
                    {CRICKET_POSITIONS.map((p) => (
                      <SelectItem key={p} value={p}>
                        {p}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              )}
            />
            {errors.position && (
              <p className="absolute left-0 bottom-1 text-xs text-red-500">
                {errors.position.message}
              </p>
            )}
          </div>

          <div className="relative pb-5">
            <Label className="text-gray-700 mb-2">Experience Level</Label>
            <div className="grid grid-cols-3 gap-2">
              {(["BEGINNER", "INTERMEDIATE", "ADVANCED"] as const).map(
                (level) => (
                  <label
                    key={level}
                    className="flex items-center justify-center gap-2 border rounded-lg px-2 py-2.5 cursor-pointer text-xs font-medium transition has-[:checked]:border-indigo-500 has-[:checked]:bg-indigo-50 has-[:checked]:text-indigo-700 text-gray-600 border-gray-300 hover:border-indigo-300"
                  >
                    <input
                      type="radio"
                      value={level}
                      {...register("experienceLevel", {
                        required: "Select your level",
                      })}
                      className="sr-only"
                    />
                    {level.charAt(0) + level.slice(1).toLowerCase()}
                  </label>
                ),
              )}
            </div>
            {errors.experienceLevel && (
              <p className="absolute left-0 bottom-1 text-xs text-red-500">
                {errors.experienceLevel.message}
              </p>
            )}
          </div>

          {serverError && (
            <p className="text-sm text-red-600 bg-red-50 border border-red-200 rounded-lg px-3 py-2">
              {serverError}
            </p>
          )}

          <button
            type="submit"
            disabled={isSubmitting}
            className="w-full cursor-pointer bg-indigo-600 hover:bg-indigo-700 disabled:bg-indigo-300 text-white font-semibold rounded-lg py-2.5 text-sm transition mt-2"
          >
            {isSubmitting ? "Creating account…" : "Create account"}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-gray-500">
          Already have an account?{" "}
          <Link
            href="/auth/login"
            className="text-indigo-600 cursor-pointer font-medium hover:underline"
          >
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
