"use client";

import { useEffect, useState } from "react";
import { api } from "@/lib/api";
import { useParams } from "next/navigation";

export default function BookingPage() {
  const params = useParams();
  const bookingRef = params.ref as string;

  const [booking, setBooking] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function load() {
      try {
        const data = await api.getBooking(bookingRef);
        setBooking(data);
      } catch (e: any) {
        setError(e.message || "Failed to load booking");
      }
      setLoading(false);
    }
    load();
  }, [bookingRef]);

  async function handleCancel() {
    try {
      const data = await api.cancelBooking(bookingRef);
      setBooking(data);
    } catch (e: any) {
      setError(e.message);
    }
  }

  async function handleMockPay() {
    try {
      const fakePaymentId = "mock_pay_" + Date.now();
      const data = await api.confirmBooking({
        bookingRef,
        razorpayPaymentId: fakePaymentId,
        razorpayOrderId: "mock_order_" + Date.now(),
        razorpaySignature: "mock_sig_" + Date.now(),
      });
      setBooking(data);
    } catch (e: any) {
      setError(e.message);
    }
  }

  if (loading)
    return (
      <div className="text-center py-32 pt-28">
        <div className="inline-block w-8 h-8 border-2 border-accent/30 border-t-accent rounded-full animate-spin mb-4" />
        <p className="text-muted">Loading booking...</p>
      </div>
    );
  if (!booking)
    return (
      <div className="text-center py-32 pt-28">
        <p className="text-accent">{error}</p>
      </div>
    );

  const statusStyles: Record<string, string> = {
    PENDING: "bg-amber-500/20 text-amber-400 border border-amber-400/30",
    CONFIRMED: "bg-emerald-900/30 text-emerald-400 border border-emerald-700/30",
    CANCELLED: "bg-red-500/20 text-red-400 border border-red-400/30",
    EXPIRED: "bg-muted/20 text-muted border border-muted/20",
  };

  return (
    <div className="max-w-2xl mx-auto px-6 pt-28 pb-12">
      <div className="glass rounded-2xl p-8 shadow-glass">
        <div className="flex items-center justify-between mb-8">
          <h1 className="font-display text-2xl text-white">Booking Details</h1>
          <span className={`text-xs font-medium px-3 py-1.5 rounded-full ${statusStyles[booking.status] || ""}`}>
            {booking.status}
          </span>
        </div>

        <div className="space-y-0">
          <div className="flex justify-between border-b border-muted/10 py-4">
            <span className="text-muted text-sm">Booking Ref</span>
            <span className="font-mono font-bold text-white">{booking.bookingRef}</span>
          </div>
          <div className="flex justify-between border-b border-muted/10 py-4">
            <span className="text-muted text-sm">Event</span>
            <span className="font-medium text-white">{booking.eventTitle}</span>
          </div>
          <div className="flex justify-between border-b border-muted/10 py-4">
            <span className="text-muted text-sm">Seats</span>
            <span className="text-white/80">{booking.seats?.map((s: any) => `${s.rowLabel}${s.seatNumber}`).join(", ")}</span>
          </div>
          <div className="flex justify-between border-b border-muted/10 py-4">
            <span className="text-muted text-sm">Total</span>
            <span className="text-xl font-bold text-accent">₹{booking.totalAmount?.toLocaleString()}</span>
          </div>
          {booking.expiresAt && booking.status === "PENDING" && (
            <div className="flex justify-between border-b border-muted/10 py-4">
              <span className="text-muted text-sm">Expires At</span>
              <span className="text-amber-400">
                {new Date(booking.expiresAt).toLocaleTimeString("en-IN")}
              </span>
            </div>
          )}
          {booking.paymentStatus && (
            <div className="flex justify-between py-4">
              <span className="text-muted text-sm">Payment</span>
              <span className="text-white/80">{booking.paymentStatus}</span>
            </div>
          )}
        </div>

        {booking.status === "PENDING" && (
          <div className="mt-8 flex gap-3">
            <button
              onClick={handleMockPay}
              className="flex-1 bg-accent text-navy-deep py-3 rounded-xl font-semibold hover:bg-accent-hover transition shadow-glow"
            >
              Simulate Payment
            </button>
            <button
              onClick={handleCancel}
              className="px-6 py-3 border border-muted/20 text-muted rounded-xl font-medium hover:border-red-400/40 hover:text-red-400 transition"
            >
              Cancel
            </button>
          </div>
        )}

        {error && (
          <div className="mt-4 bg-accent/10 border border-accent/20 rounded-xl px-4 py-3">
            <p className="text-accent text-sm">{error}</p>
          </div>
        )}
      </div>
    </div>
  );
}
