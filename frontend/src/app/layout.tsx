import type { Metadata } from "next";
import "./globals.css";
import NavBar from "./NavBar";

export const metadata: Metadata = {
  title: "SeatSync — Event Ticket Booking",
  description: "Real-time event ticket booking with distributed seat locking",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body className="min-h-screen">
        <NavBar />
        <main>{children}</main>

        {/* Footer */}
        <footer className="border-t border-muted/10 mt-20">
          <div className="max-w-7xl mx-auto px-6 py-10 flex flex-col md:flex-row items-center justify-between gap-4">
            <div className="flex items-center gap-2">
              <span className="font-display text-lg text-white">SeatSync</span>
              <span className="text-muted text-sm">— Real-time ticket booking</span>
            </div>
            <p className="text-muted/60 text-xs">&copy; 2026 SeatSync. All rights reserved.</p>
          </div>
        </footer>
      </body>
    </html>
  );
}
