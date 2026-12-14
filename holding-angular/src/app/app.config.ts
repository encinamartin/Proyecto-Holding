// Importa las funciones base para configurar proveedores globales, rutas y peticiones HTTP en Angular.
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';

// Importa el árbol de rutas de la aplicación para registrarlo en el router.
import { routes } from './app.routes';

// Define la configuración principal de la aplicación con manejo global de errores, rutas y HttpClient.
export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient()
  ]
};