"use client";

import { useState } from "react";
import { api } from "@/lib/api";
import { useRouter } from "next/navigation";

export default function LoginPage() {
  const router = useRouter();
  const [isRegister, setIsRegister] = useState(false);
  const [form, setForm] = useState({ name: "", email: "", password: "", phone: "" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const res: any = isRegister
        ? await api.register(form)
        : await api.login({ email: form.email, password: form.password });

      localStorage.setItem("token", res.token);
      localStorage.setItem("userId", String(res.userId));
      localStorage.setItem("userName", res.name);
      window.dispatchEvent(new Event("storage"));
      router.push("/");
    } catch (err: any) {
      setError(err.message || "Authentication failed");
    }
    setLoading(false);
  }

  const inputClass =
    "w-full px-5 py-3 bg-navy-deep/60 border border-muted/20 rounded-xl text-sm text-white placeholder-muted focus:outline-none focus:border-accent/50 focus:ring-1 focus:ring-accent/30 transition";

  return (
    <div className="min-h-screen flex items-center justify-center px-4 pt-20">
      <div className="absolute inset-0 bg-hero-gradient -z-10" />
      <div className="absolute top-20 left-1/4 w-80 h-80 bg-accent/5 rounded-full blur-[120px] -z-10" />
      <div className="absolute bottom-20 right-1/4 w-96 h-96 bg-muted/5 rounded-full blur-[140px] -z-10" />

      <div className="glass rounded-2xl p-8 w-full max-w-md shadow-glass">
        <div className="text-center mb-8">
          <h1 className="font-display text-3xl text-white mb-2">
            {isRegister ? "Create Account" : "Welcome Back"}
          </h1>
          <p className="text-muted text-sm">
            {isRegister
              ? "Join SeatSync to book your favourite events"
              : "Sign in to continue to SeatSync"}
          </p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          {isRegister && (
            <>
              <input
                type="text"
                placeholder="Full Name"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                className={inputClass}
                required
              />
              <input
                type="tel"
                placeholder="Phone (optional)"
                value={form.phone}
                onChange={(e) => setForm({ ...form, phone: e.target.value })}
                className={inputClass}
              />
            </>
          )}
          <input
            type="email"
            placeholder="Email"
            value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })}
            className={inputClass}
            required
          />
          <input
            type="password"
            placeholder="Password"
            value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })}
            className={inputClass}
            required
            minLength={6}
          />

          {error && (
            <div className="bg-accent/10 border border-accent/20 rounded-xl px-4 py-3">
              <p className="text-accent text-sm">{error}</p>
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-accent text-white py-3 rounded-xl font-medium hover:bg-accent-hover transition shadow-glow disabled:opacity-50 mt-2"
          >
            {loading ? "Please wait..." : isRegister ? "Create Account" : "Sign In"}
          </button>
        </form>

        <div className="flex items-center gap-3 my-6">
          <div className="flex-1 h-px bg-muted/20" />
          <span className="text-muted/60 text-xs">or</span>
          <div className="flex-1 h-px bg-muted/20" />
        </div>

        <p className="text-center text-sm text-muted">
          {isRegister ? "Already have an account?" : "Don't have an account?"}{" "}
          <button
            onClick={() => setIsRegister(!isRegister)}
            className="text-accent font-medium hover:text-accent-hover transition"
          >
            {isRegister ? "Sign In" : "Create Account"}
          </button>
        </p>
      </div>
    </div>
  );
}
