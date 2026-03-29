"use client";

import { useState } from "react";
import { api } from "@/lib/api";

interface Message {
  role: "user" | "assistant";
  content: string;
  recommendations?: { eventId: number; title: string; reason: string }[];
}

export default function ChatPage() {
  const [messages, setMessages] = useState<Message[]>([
    {
      role: "assistant",
      content:
        "Hi! I'm the SeatSync AI assistant. Ask me about events — e.g. \"What concerts are happening in Mumbai?\" or \"Suggest something fun this weekend.\"",
    },
  ]);
  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleSend() {
    if (!input.trim() || loading) return;

    const userMsg: Message = { role: "user", content: input };
    setMessages((prev) => [...prev, userMsg]);
    setInput("");
    setLoading(true);

    try {
      const res = await api.recommend(input);
      const botMsg: Message = {
        role: "assistant",
        content: res.message,
        recommendations: res.recommendations,
      };
      setMessages((prev) => [...prev, botMsg]);
    } catch {
      setMessages((prev) => [
        ...prev,
        { role: "assistant", content: "Sorry, I could not process your request. Please try again." },
      ]);
    }
    setLoading(false);
  }

  return (
    <div className="max-w-2xl mx-auto flex flex-col h-[calc(100vh-6rem)] pt-24 px-6">
      <h1 className="font-display text-2xl text-white mb-6">AI Event Assistant</h1>

      {/* Messages */}
      <div className="flex-1 overflow-y-auto space-y-4 mb-4 pr-2">
        {messages.map((msg, i) => (
          <div
            key={i}
            className={`flex ${msg.role === "user" ? "justify-end" : "justify-start"}`}
          >
            <div
              className={`max-w-[80%] rounded-2xl px-5 py-3 text-sm ${
                msg.role === "user"
                  ? "bg-accent text-white rounded-br-sm"
                  : "glass rounded-bl-sm"
              }`}
            >
              <p className="whitespace-pre-wrap leading-relaxed">{msg.content}</p>

              {msg.recommendations && msg.recommendations.length > 0 && (
                <div className="mt-3 space-y-2">
                  {msg.recommendations.map((rec) => (
                    <a
                      key={rec.eventId}
                      href={`/events/${rec.eventId}`}
                      className="block bg-accent/10 border border-accent/20 rounded-xl p-3 hover:bg-accent/20 transition"
                    >
                      <p className="font-medium text-accent">{rec.title}</p>
                      <p className="text-xs text-muted mt-0.5">{rec.reason}</p>
                    </a>
                  ))}
                </div>
              )}
            </div>
          </div>
        ))}
        {loading && (
          <div className="flex justify-start">
            <div className="glass rounded-2xl rounded-bl-sm px-5 py-3 text-sm text-muted">
              <div className="flex items-center gap-2">
                <div className="w-1.5 h-1.5 bg-accent rounded-full animate-bounce" style={{ animationDelay: "0ms" }} />
                <div className="w-1.5 h-1.5 bg-accent rounded-full animate-bounce" style={{ animationDelay: "150ms" }} />
                <div className="w-1.5 h-1.5 bg-accent rounded-full animate-bounce" style={{ animationDelay: "300ms" }} />
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Input */}
      <div className="flex gap-3 pb-4">
        <input
          type="text"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && handleSend()}
          placeholder="Ask about events..."
          className="flex-1 px-5 py-3 bg-navy-deep/60 border border-muted/20 rounded-full text-sm text-white placeholder-muted focus:outline-none focus:border-accent/50 focus:ring-1 focus:ring-accent/30 transition"
        />
        <button
          onClick={handleSend}
          disabled={loading || !input.trim()}
          className="px-6 py-3 bg-accent text-navy-deep font-semibold rounded-full text-sm hover:bg-accent-hover transition shadow-glow disabled:opacity-50"
        >
          Send
        </button>
      </div>
    </div>
  );
}
