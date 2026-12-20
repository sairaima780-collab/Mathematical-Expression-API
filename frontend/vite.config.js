import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'
import { VitePWA } from 'vite-plugin-pwa'

export default defineConfig({
  devtools: {
    apply: 'serve',
  },

  plugins: [
    react(),

    VitePWA({
      registerType: 'prompt',

      manifest: {
        name: 'Math Expression API',
        short_name: 'Math API',
        description: 'A mathematical expression parser and evaluator',
        theme_color: '#1e3a5f',
        background_color: '#eef5fb',
        display: 'standalone',
        start_url: '/',
        icons: [
          {
            src: '/pwa-192x192.png',
            sizes: '192x192',
            type: 'image/png',
          },
          {
            src: '/pwa-512x512.png',
            sizes: '512x512',
            type: 'image/png',
          },
        ],
      },
    }),
  ],
})