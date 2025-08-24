import { environment as devEnvironment } from "./env";
import { environment as prodEnvironment } from "./env.prod";

// Determine which environment to use
const isProduction = import.meta.env.PROD || process.env.NODE_ENV === "production";

export const environment = isProduction ? prodEnvironment : devEnvironment;
