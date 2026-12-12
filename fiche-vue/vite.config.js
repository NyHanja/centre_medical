import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],

  // L'application sera publiee par Tomcat a l'adresse /fiche/
  base: '/fiche/',

  resolve: {
    alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) }
  },

  // En developpement (npm run dev), les appels a l'API sont transmis a Tomcat
  server: {
    proxy: {
      '/centre-medical/api': 'http://localhost:8080'
    }
  }
})