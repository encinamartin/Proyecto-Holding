// Importa la función para arrancar una aplicación Angular standalone en el navegador.
import { bootstrapApplication } from '@angular/platform-browser';
// Importa la configuración global de proveedores y el componente raíz de la aplicación.
import { appConfig } from './app/app.config';
import { App } from './app/app';

// Inicializa la aplicación con el componente principal y registra en consola si ocurre un error al arrancar.
bootstrapApplication(App, appConfig)
  .catch((err) => console.error(err));