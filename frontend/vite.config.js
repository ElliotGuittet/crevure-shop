import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// En dev (npm run dev), /api est renvoyé vers le backend lancé sur le PC.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
