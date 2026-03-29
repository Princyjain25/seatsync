import type { Config } from "tailwindcss";

const config: Config = {
  content: ["./src/**/*.{js,ts,jsx,tsx,mdx}"],
  theme: {
    extend: {
      colors: {
        bg: {
          dark: "#2d3250",
          card: "#424769",
        },
        accent: "#f9b17a",
        "accent-hover": "#ffca9e",
        muted: "#6b6f9d",
        slate: "#424769",
        navy: "#2d3250",
        "navy-deep": "#232740",
      },
      backgroundImage: {
        "hero-gradient":
          "linear-gradient(135deg, #232740 0%, #2d3250 40%, #363b5e 100%)",
      },
      boxShadow: {
        glass: "0 8px 32px rgba(0, 0, 0, 0.3)",
        "glass-hover": "0 12px 40px rgba(249, 177, 122, 0.12)",
        glow: "0 0 20px rgba(249, 177, 122, 0.25)",
      },
      fontFamily: {
        sans: ["Raleway", "system-ui", "sans-serif"],
        display: ["Raleway", "system-ui", "sans-serif"],
      },
    },
  },
  plugins: [],
};
export default config;
