"use client";

import { useEffect, useState } from "react";
import { api } from "@/lib/api";
import { useParams, useRouter } from "next/navigation";

interface Seat {
  id: number;
  rowLabel: string;
  seatNumber: number;
  category: string;
  price: number;
  status: string;
}

interface SeatRow {
  rowLabel: string;
  category: string;
  seats: Seat[];
}

export default function EventDetailPage() {
  const params = useParams();
  const router = useRouter();
  const eventId = Number(params.id);

  const [event, setEvent] = useState<any>(null);
  const [seatMap, setSeatMap] = useState<SeatRow[]>([]);
  const [selectedSeats, setSelectedSeats] = useState<Seat[]>([]);
  const [loading, setLoading] = useState(true);
  const [booking, setBooking] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function load() {
      try {
        const [ev, sm] = await Promise.all([
          api.getEvent(eventId),
          api.getSeatMap(eventId),
        ]);
        setEvent(ev);
        setSeatMap(sm.rows || []);
      } catch {
        setError("Failed to load event");
      }
      setLoading(false);
    }
    load();
  }, [eventId]);

  function toggleSeat(seat: Seat) {
    if (seat.status !== "AVAILABLE") return;
    setSelectedSeats((prev) =>
      prev.find((s) => s.id === seat.id)
        ? prev.filter((s) => s.id !== seat.id)
        : [...prev, seat]
    );
  }

  async function handleHold() {
    const userId = localStorage.getItem("userId");
    if (!userId) {
      router.push("/login");
      return;
    }
    setBooking(true);
    setError("");
    try {
      const res = await api.holdSeats({
        eventId,
        userId: Number(userId),
        seatIds: selectedSeats.map((s) => s.id),
      });
      router.push(`/booking/${res.bookingRef}`);
    } catch (e: any) {
      setError(e.message || "Failed to hold seats");
    }
    setBooking(false);
  }

  const total = selectedSeats.reduce((sum, s) => sum + s.price, 0);

  const seatColor = (seat: Seat) => {
    if (selectedSeats.find((s) => s.id === seat.id))
      return "bg-accent text-navy-deep shadow-glow scale-110";
    if (seat.status === "BOOKED")
      return "bg-muted/20 text-muted/40 cursor-not-allowed";
    if (seat.status === "LOCKED")
      return "bg-amber-500/20 text-amber-400/60 cursor-not-allowed ring-1 ring-amber-400/30";
    return "bg-emerald-900/30 text-emerald-400 hover:bg-emerald-800/50 hover:scale-105 cursor-pointer";
  };

  if (loading)
    return (
      <div className="text-center py-32 pt-28">
        <div className="inline-block w-8 h-8 border-2 border-accent/30 border-t-accent rounded-full animate-spin mb-4" />
        <p className="text-muted">Loading event...</p>
      </div>
    );
  if (!event)
    return (
      <div className="text-center py-32 pt-28">
        <p className="text-accent">{error || "Event not found"}</p>
      </div>
    );

  return (
    <div>
      {/* Event Header */}
      <section className="bg-hero-gradient pt-28 pb-12 px-6 relative overflow-hidden">
        <div className="absolute top-0 right-0 w-96 h-96 bg-accent/5 rounded-full blur-[120px]" />
        <div className="relative max-w-7xl mx-auto">
          <span className="inline-block text-xs font-medium bg-accent/20 text-accent px-3 py-1 rounded-full mb-3">
            {event.category}
          </span>
          <h1 className="font-display text-3xl md:text-4xl text-white mb-2">{event.title}</h1>
          <p className="text-muted mt-1">
            {event.venue} &middot; {event.city} &middot;{" "}
            {new Date(event.eventDate).toLocaleDateString("en-IN", {
              weekday: "long",
              day: "numeric",
              month: "long",
              year: "numeric",
              hour: "2-digit",
              minute: "2-digit",
            })}
          </p>
          <p className="text-sm text-accent/70 mt-2">{event.availableSeats} seats available</p>
        </div>
      </section>

      {/* Seat Map */}
      <section className="max-w-7xl mx-auto px-6 py-10">
        <div className="glass rounded-2xl p-6 md:p-8">
          <h2 className="font-display text-xl text-white mb-5">Select Your Seats</h2>

          {/* Legend */}
          <div className="flex flex-wrap gap-5 mb-6 text-xs text-white/70">
            <span className="flex items-center gap-2">
              <span className="w-5 h-5 rounded bg-emerald-900/30 border border-emerald-700/30" /> Available
            </span>
            <span className="flex items-center gap-2">
              <span className="w-5 h-5 rounded bg-accent shadow-glow" /> Selected
            </span>
            <span className="flex items-center gap-2">
              <span className="w-5 h-5 rounded bg-amber-500/20 border border-amber-400/30" /> Locked
            </span>
            <span className="flex items-center gap-2">
              <span className="w-5 h-5 rounded bg-muted/20" /> Booked
            </span>
          </div>

          {/* Stage */}
          <div className="text-center mb-8">
            <div className="inline-block bg-gradient-to-r from-accent/0 via-accent/30 to-accent/0 text-muted text-xs tracking-[0.3em] uppercase px-20 py-2 rounded-t-2xl border-b border-accent/20">
              Stage
            </div>
          </div>

          {/* Rows */}
          <div className="space-y-2">
            {seatMap.map((row) => (
              <div key={row.rowLabel} className="flex items-center gap-3">
                <span className="w-8 text-xs text-accent/60 font-mono text-right">{row.rowLabel}</span>
                <div className="flex gap-1.5 flex-wrap">
                  {row.seats.map((seat) => (
                    <button
                      key={seat.id}
                      onClick={() => toggleSeat(seat)}
                      disabled={seat.status !== "AVAILABLE"}
                      className={`w-8 h-8 rounded-md text-[10px] font-medium transition-all duration-200 ${seatColor(seat)}`}
                      title={`${row.rowLabel}${seat.seatNumber} · ${seat.category} · ₹${seat.price}`}
                    >
                      {seat.seatNumber}
                    </button>
                  ))}
                </div>
                <span className="text-[10px] text-muted/60 ml-2 hidden md:inline">{row.category}</span>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Booking Bar */}
      {selectedSeats.length > 0 && (
        <div className="fixed bottom-0 left-0 right-0 glass border-t border-accent/10 p-4 z-40">
          <div className="max-w-7xl mx-auto flex items-center justify-between">
            <div>
              <span className="text-sm text-muted">
                {selectedSeats.length} seat(s) selected
              </span>
              <span className="ml-4 text-xl font-bold text-accent">₹{total.toLocaleString()}</span>
            </div>
            <button
              onClick={handleHold}
              disabled={booking}
              className="bg-accent text-navy-deep font-semibold px-8 py-3 rounded-full hover:bg-accent-hover transition shadow-glow disabled:opacity-50"
            >
              {booking ? "Holding..." : "Hold & Pay →"}
            </button>
          </div>
          {error && (
            <p className="text-accent text-sm mt-2 text-center">{error}</p>
          )}
        </div>
      )}
    </div>
  );
}
