import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Dev: Vite on :5173 proxies /api (REST) and /oauth2 (token endpoint) to Spring Boot on :8080.
// Build: output goes into Spring Boot's static folder so one jar serves everything.
export default defineConfig({
  plugins: [react()],
  server: { proxy: { '/api': 'http://localhost:8080', '/oauth2': 'http://localhost:8080' } },
  build: { outDir: '../src/main/resources/static', emptyOutDir: true },
});
