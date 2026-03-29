"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";

export default function NavBar() {
  const [scrolled, setScrolled] = useState(false);
  const [userName, setUserName] = useState<string | null>(null);
  const router = useRouter();

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 40);
    window.addEventListener("scroll", onScroll);
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  useEffect(() => {
    setUserName(localStorage.getItem("userName"));
    const onStorage = () => setUserName(localStorage.getItem("userName"));
    window.addEventListener("storage", onStorage);
    return () => window.removeEventListener("storage", onStorage);
  }, []);

  function handleLogout() {
    localStorage.removeItem("token");
    localStorage.removeItem("userId");
    localStorage.removeItem("userName");
    setUserName(null);
    router.push("/");
  }

  return (
    <nav
      className={`fixed top-0 left-0 right-0 z-50 transition-all duration-300 ${
        scrolled
          ? "bg-navy-deep/95 backdrop-blur-md border-b border-muted/10 shadow-lg"
          : "bg-transparent"
      }`}
    >
      <div className="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between">
        <Link href="/" className="font-display text-2xl text-white hover:text-accent transition">
          Seat<span className="text-accent">Sync</span>
        </Link>
        <div className="flex items-center gap-6">
          <Link
            href="/"
            className="text-sm text-muted hover:text-white transition"
          >
            Events
          </Link>
          <Link
            href="/bookings"
            className="text-sm text-muted hover:text-white transition"
          >
            My Bookings
          </Link>
          <Link
            href="/chat"
            className="text-sm text-muted hover:text-white transition"
          >
            AI Assistant
          </Link>
          {userName ? (
            <div className="flex items-center gap-3">
              <span className="text-sm text-accent font-semibold">{userName}</span>
              <button
                onClick={handleLogout}
                className="text-sm text-muted hover:text-white transition"
              >
                Logout
              </button>
            </div>
          ) : (
            <Link
              href="/login"
              className="text-sm bg-accent text-navy-deep font-semibold px-5 py-2 rounded-full hover:bg-accent-hover transition shadow-glow"
            >
              Login
            </Link>
          )}
        </div>
      </div>
    </nav>
  );
}
