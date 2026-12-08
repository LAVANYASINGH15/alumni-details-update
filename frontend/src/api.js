import axios from 'axios';

// Same-origin calls (Vite proxies /api to Spring Boot). The session cookie is sent
// automatically; axios copies the XSRF-TOKEN cookie into the X-XSRF-TOKEN header (CSRF).
export const api = axios.create({
  baseURL: '/api',
  withCredentials: true,
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN',
});

// Session expired while using the app -> back to the sign-in page.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response && error.response.status;
    const url = (error.config && error.config.url) || '';
    if (status === 401 && url !== '/me' && !window.location.pathname.startsWith('/signin')) {
      window.location.href = '/signin?error=session_expired';
    }
    return Promise.reject(error);
  }
);

/** Turns any axios failure into { message, fieldErrors, status } for the UI. */
export function parseError(err) {
  if (err && err.response) {
    const data = err.response.data;
    if (data && typeof data === 'object' && data.message) {
      return { message: data.message, fieldErrors: data.fieldErrors || {}, status: err.response.status };
    }
    return { message: 'The server could not complete the request.', fieldErrors: {}, status: err.response.status };
  }
  if (err && err.request) {
    return { message: 'Cannot reach the server. Check your connection and try again.', fieldErrors: {}, status: 0 };
  }
  return { message: (err && err.message) || 'Unexpected error.', fieldErrors: {}, status: -1 };
}
