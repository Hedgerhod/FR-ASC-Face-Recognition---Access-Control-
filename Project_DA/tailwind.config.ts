import type { Config } from "tailwindcss";

const config: Config = {
    theme: {
        extend: {
            fontFamily: {
                roboto: ["Roboto", "sans-serif"],
            },
            screen: {
                laptop: { max: "1980px" },
            },
        },
    },
    content: ["./src/**/*.{js,ts,jsx,tsx}"],
    plugins: [],
};

export default config;
