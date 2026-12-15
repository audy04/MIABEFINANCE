import { fileURLToPath, URL } from 'node:url';
import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

// En développement, l'API Spring Boot tourne sur le port 8080 : Vite lui transmet les appels.
// Autre adresse possible avec la variable API_URL (ex. API_URL=http://localhost:8081 npm run dev).
const api = process.env.API_URL ?? 'http://localhost:8080';

export default defineConfig({
  plugins: [vue()],
  css: { postcss: {} },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src/', import.meta.url)),
      '@content': fileURLToPath(new URL('./src/content/', import.meta.url)),
    },
  },
  server: {
    port: 9000,
    proxy: {
      '/api': api,
      '/management': api,
    },
  },
  build: {
    outDir: 'dist',
    emptyOutDir: true,
    chunkSizeWarningLimit: 1500,
  },
});
