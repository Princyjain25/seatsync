"use client";

import { useEffect, useState } from "react";
import { api } from "@/lib/api";
import Link from "next/link";
import Image from "next/image";

interface Event {
  id: number;
  title: string;
  category: string;
  venue: string;
  city: string;
  eventDate: string;
  availableSeats: number;
  priceMin: number;
  priceMax: number;
  imageUrl: string | null;
}

const categoryImages: Record<string, string> = {
  CONCERT:
    "https://images.unsplash.com/photo-1493225457124-a3eb161ffa5f?w=600&h=400&fit=crop",
  SPORTS:
    "https://images.unsplash.com/photo-1531415074968-036ba1b575da?w=600&h=400&fit=crop",
  CONFERENCE:
    "https://images.unsplash.com/photo-1505373877841-8d25f7d46678?w=600&h=400&fit=crop",
  MOVIE:
    "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=600&h=400&fit=crop",
};

const heroImages = [
  "https://images.unsplash.com/photo-1459749411175-04bf5292ceea?w=1200&h=600&fit=crop",
  "https://images.unsplash.com/photo-1493225457124-a3eb161ffa5f?w=1200&h=600&fit=crop",
  "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=1200&h=600&fit=crop",
];

export default function HomePage() {
  const [events, setEvents] = useState<Event[]>([]);
  const [loading, setLoading] = useState(true);
  const [city, setCity] = useState("");
  const [category, setCategory] = useState("");

  useEffect(() => {
    fetchEvents();
  }, []);

  async function fetchEvents() {
    setLoading(true);
    try {
      const params = new URLSearchParams();
      if (city) params.set("city", city);
      if (category) params.set("category", category);
      const data = await api.getEvents(params.toString());
      setEvents(data.content || []);
    } catch {
      setEvents([]);
    }
    setLoading(false);
  }

  return (
    <div>
      {/* Hero Banner */}
      <section className="relative pt-20 overflow-hidden">
        <div className="absolute inset-0">
          <Image
            src={heroImages[0]}
            alt="Live event"
            fill
            className="object-cover"
            priority
          />
          <div className="absolute inset-0 bg-gradient-to-r from-navy-deep via-navy-deep/90 to-navy-deep/60" />
        </div>
        <div className="relative max-w-7xl mx-auto px-6 py-20 md:py-28">
          <h1 className="font-display text-4xl md:text-5xl text-white mb-3">
            Experience Live. <span className="text-accent">Book Instantly.</span>
          </h1>
          <p className="text-muted text-lg max-w-xl mb-8">
            Discover concerts, sports, movies &amp; more — with real-time seat selection and instant booking.
          </p>

          {/* Filters */}
          <div className="flex flex-wrap gap-3">
            <input
              type="text"
              placeholder="Search by city..."
              value={city}
              onChange={(e) => setCity(e.target.value)}
              className="px-5 py-3 bg-navy-deep/60 backdrop-blur border border-muted/20 rounded-full text-sm text-white placeholder-muted focus:outline-none focus:border-accent/50 focus:ring-1 focus:ring-accent/30 w-52"
            />
            <select
              value={category}
              onChange={(e) => setCategory(e.target.value)}
              className="px-5 py-3 bg-navy-deep/60 backdrop-blur border border-muted/20 rounded-full text-sm text-white focus:outline-none focus:border-accent/50 focus:ring-1 focus:ring-accent/30"
            >
              <option value="">All Categories</option>
              <option value="CONCERT">Concert</option>
              <option value="SPORTS">Sports</option>
              <option value="CONFERENCE">Conference</option>
              <option value="MOVIE">Movie</option>
            </select>
            <button
              onClick={fetchEvents}
              className="px-7 py-3 bg-accent text-navy-deep font-semibold rounded-full text-sm hover:bg-accent-hover transition shadow-glow"
            >
              Search Events
            </button>
          </div>
        </div>
      </section>

      {/* Event Cards */}
      <section className="max-w-7xl mx-auto px-6 py-12">
        <h2 className="font-display text-2xl text-white mb-8">Upcoming Events</h2>
        {loading ? (
          <div className="text-muted text-center py-20">
            <div className="inline-block w-8 h-8 border-2 border-accent/30 border-t-accent rounded-full animate-spin mb-4" />
            <p>Loading events...</p>
          </div>
        ) : events.length === 0 ? (
          <div className="text-center py-20">
            <p className="text-5xl mb-4 opacity-30">🎭</p>
            <p className="text-muted text-lg">No events found</p>
            <p className="text-muted/50 text-sm mt-1">Try adjusting your filters</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {events.map((event) => (
              <Link
                key={event.id}
                href={`/events/${event.id}`}
                className="glass glass-hover rounded-2xl overflow-hidden group transition-all duration-300"
              >
                <div className="h-44 relative overflow-hidden">
                  <Image
                    src={
                      event.imageUrl ||
                      categoryImages[event.category] ||
                      heroImages[1]
                    }
                    alt={event.title}
                    fill
                    className="object-cover group-hover:scale-105 transition-transform duration-500"
                  />
                  <div className="absolute inset-0 bg-gradient-to-t from-bg-card via-bg-card/40 to-transparent" />
                  <div className="absolute top-3 right-3 glass-light px-3 py-1 rounded-full">
                    <span className="text-xs text-accent font-semibold">{event.category}</span>
                  </div>
                </div>
                <div className="p-5">
                  <div className="flex items-center gap-2 text-muted text-xs mb-2">
                    <span>📍 {event.city}</span>
                  </div>
                  <h2 className="text-lg font-semibold text-white group-hover:text-accent transition">
                    {event.title}
                  </h2>
                  <p className="text-sm text-muted mt-1">{event.venue}</p>
                  <p className="text-sm text-muted/60 mt-1">
                    {new Date(event.eventDate).toLocaleDateString("en-IN", {
                      weekday: "short",
                      day: "numeric",
                      month: "short",
                      year: "numeric",
                      hour: "2-digit",
                      minute: "2-digit",
                    })}
                  </p>
                  <div className="flex items-center justify-between mt-4 pt-3 border-t border-muted/10">
                    <span className="text-accent font-bold">
                      ₹{event.priceMin} — ₹{event.priceMax}
                    </span>
                    <span className="text-xs text-muted/70">
                      {event.availableSeats} seats left
                    </span>
                  </div>
                </div>
              </Link>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
