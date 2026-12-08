const DEFAULT_BACKEND_PATH = '/api/v1';

// Support both relative proxy URLs (e.g. /api/v1 via Vercel rewrites or Vite dev proxy)
// and explicit absolute backend URLs (e.g. https://<service>.onrender.com/api/v1).
const rawEnvUrl = (import.meta.env.VITE_BACKEND_URL || import.meta.env.VITE_API_URL || '').trim();
const isNonLocalBrowser =
  typeof window !== 'undefined' &&
  !['localhost', '127.0.0.1', '::1'].includes(window.location.hostname);
const pointsToLocalhost = /^https?:\/\/(localhost|127\.0\.0\.1|\[::1\])(:|\/|$)/i.test(rawEnvUrl);
const envUrl = isNonLocalBrowser && pointsToLocalhost ? DEFAULT_BACKEND_PATH : rawEnvUrl;
const isValidUrl = envUrl.startsWith('http://') || envUrl.startsWith('https://') || envUrl.startsWith('/');
const rawUrl = (isValidUrl ? envUrl : DEFAULT_BACKEND_PATH).replace(/\/$/, '');
export const BACKEND_URL = rawUrl.endsWith('/api/v1') ? rawUrl : `${rawUrl}/api/v1`;
export const SERVICE_FLAGS = {
  bbps: String(import.meta.env.VITE_SERVICE_BBPS_ENABLED ?? 'true') === 'true',
};
