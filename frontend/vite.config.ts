import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// In development the React app runs on http://localhost:5173 and Spring Boot on :8080.
// These paths are proxied to Spring Boot so the browser sees one origin, exactly as in
// production. changeOrigin stays false, so Spring sees Host: localhost:5173 and builds
// the Google sign-in redirect URL for this port.
// (The short form `'/api': backend` would switch changeOrigin on, so each path is
// spelled out.)
const backend = { target: 'http://localhost:8080', changeOrigin: false }

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      '/api': backend,
      '/oauth2': backend,
      '/login/oauth2': backend,
      '/logout': backend,
      '/actuator': backend,
    },
  },
})
