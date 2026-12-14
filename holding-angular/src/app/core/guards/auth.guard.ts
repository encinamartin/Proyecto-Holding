// Importa las herramientas de Angular para obtener servicios, proteger rutas y navegar entre pantallas.
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
// Importa el servicio que sabe si el usuario tiene sesión iniciada y cuál es su rol.
import { AuthService } from '../services/auth.service';

// Controla si el usuario puede entrar a una pantalla según su sesión y su rol.
export const authGuard: CanActivateFn = (route) => {
  // Obtiene el servicio de sesión y el navegador interno de la aplicación.
  const authService = inject(AuthService);
  const router = inject(Router);

  // Si no hay sesión activa, manda al usuario a la pantalla de inicio de sesión.
  if (!authService.estaAutenticado()) {
    return router.createUrlTree(['/login']);
  }

  // Toma los roles permitidos para esta pantalla y los pasa a mayúsculas para compararlos igual.
  const rolesPermitidos = (route.data?.['roles'] as string[] | undefined)?.map((r) =>
    r.toUpperCase()
  );

  // Si la pantalla exige ciertos roles y el usuario no tiene uno permitido, lo envía a su inicio.
  if (rolesPermitidos && rolesPermitidos.length > 0) {
    const rolActual = authService.rol();
    if (!rolesPermitidos.includes(rolActual)) {
      return router.createUrlTree([authService.rutaPorRol(rolActual)]);
    }
  }

  // Si pasó todas las revisiones, le permite ver la pantalla solicitada.
  return true;
};