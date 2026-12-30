/** Where the gateway runs. Both the development server and the preview forward `/api` to it. */
export const GATEWAY_URL = process.env.GATEWAY_URL ?? 'http://localhost:8080';
