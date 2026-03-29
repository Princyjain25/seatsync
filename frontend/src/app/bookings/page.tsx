"use client";

import { useEffect, useState } from "react";
import { api } from "@/lib/api";
import Link from "next/link";

export default function MyBookingsPage() {
  const [bookings, setBookings] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function load() {
      const userId = localStorage.getItem("userId");
      if (!userId) {
        setLoading(false);
        return;
      }
      try {
        const data = await api.getUserBookings(Number(userId));
        setBookings(data || []);
      } catch {
        setBookings([]);
      }
      setLoading(false);
    }
    load();
  }, []);

  const statusStyles: Record<string, string> = {
    PENDING: "bg-amber-500/20 text-amber-400 border border-amber-400/30",
    CONFIRMED: "bg-emerald-900/30 text-emerald-400 border border-emerald-700/30",
    CANCELLED: "bg-red-500/20 text-red-400 border border-red-400/30",
    EXPIRED: "bg-muted/20 text-muted border border-muted/20",
  };

  if (loading)
    return (
      <div className="text-center py-32 pt-28">
        <div className="inline-block w-8 h-8 border-2 border-accent/30 border-t-accent rounded-full animate-spin mb-4" />
        <p className="text-muted">Loading bookings...</p>
      </div>
    );

  return (
    <div className="max-w-4xl mx-auto px-6 pt-28 pb-12">
      <h1 className="font-display text-3xl text-white mb-8">My Bookings</h1>

      {bookings.length === 0 ? (
        <div className="text-center py-20">
          <p className="text-5xl mb-4 opacity-30">🎫</p>
          <p className="text-muted text-lg">No bookings yet</p>
          <Link
            href="/"
            className="inline-block mt-4 px-6 py-2 bg-accent text-white rounded-full text-sm hover:bg-accent-hover transition shadow-glow"
          >
            Browse Events
          </Link>
        </div>
      ) : (
        <div className="space-y-4">
          {bookings.map((b: any) => (
            <Link
              key={b.bookingRef}
              href={`/booking/${b.bookingRef}`}
              className="block glass glass-hover rounded-2xl p-6 transition-all duration-300"
            >
              <div className="flex items-center justify-between">
                <div>
                  <p className="font-semibold text-white">{b.eventTitle}</p>
                  <p className="text-sm text-muted/60 font-mono mt-1">{b.bookingRef}</p>
                </div>
                <div className="text-right">
                  <span className={`text-xs font-medium px-3 py-1 rounded-full ${statusStyles[b.status] || ""}`}>
                    {b.status}
                  </span>
                  <p className="text-accent font-bold mt-2">₹{b.totalAmount?.toLocaleString()}</p>
                </div>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
