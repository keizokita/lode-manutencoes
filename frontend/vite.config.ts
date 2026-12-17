import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    // Em desenvolvimento, /api vai para o back-end; no Docker, o nginx faz o mesmo (ADR-0011)
    proxy: {
      '/api': `http://localhost:${process.env.SERVER_PORT ?? 8080}`,
    },
  },
})
