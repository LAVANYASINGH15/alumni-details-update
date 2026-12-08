import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The browser only ever talks to http://localhost:5173. Vite forwards API and OAuth
// URLs to Spring Boot, so cookies are same-origin and the Google redirect URI is
// http://localhost:5173/login/oauth2/code/google
const backend = 'http://localhost:8080';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': backend,
      '/oauth2': backend,
      '/login/oauth2': backend,
    },
  },
});
